package com.restaurant.app.service;

import com.restaurant.app.dto.ComandaResponse;
import com.restaurant.app.entity.*;
import com.restaurant.app.entity.Comanda.StatusComanda;
import com.restaurant.app.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Adauga si scade produse pe o comanda, impreuna cu stocul si consumul. */
@Service
@Transactional
public class ComandaProduseService {

    private final ComandaRepository comenzi;
    private final ComandaLinieRepository linii;
    private final MeniuRepository meniu;
    private final MasaRepository mese;
    private final RetetaRepository retete;
    private final InventarRepository inventar;
    private final CiornaFacturaLinieRepository liniiCiorne;
    private final ComandaService comandaService;
    private final JdbcTemplate jdbc;

    public ComandaProduseService(ComandaRepository comenzi, ComandaLinieRepository linii,
            MeniuRepository meniu, MasaRepository mese, RetetaRepository retete,
            InventarRepository inventar, CiornaFacturaLinieRepository liniiCiorne,
            ComandaService comandaService, JdbcTemplate jdbc) {
        this.comenzi = comenzi;
        this.linii = linii;
        this.meniu = meniu;
        this.mese = mese;
        this.retete = retete;
        this.inventar = inventar;
        this.liniiCiorne = liniiCiorne;
        this.comandaService = comandaService;
        this.jdbc = jdbc;
    }

    public ComandaResponse deschide(Long masaId) {
        Masa masa = mese.findByIdForUpdate(masaId)
                .orElseThrow(() -> eroare(HttpStatus.NOT_FOUND, "Masa nu exista."));
        ComandaResponse activa = comandaService.getComandaActivaByMasaId(masaId);
        if (activa != null) {
            return activa;
        }
        Comanda comanda = new Comanda();
        comanda.setMasa(masa);
        comanda.setNumarComanda("CMD-" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS")));
        comanda.setStatus(StatusComanda.deschisa);
        masa.setOcupata(true);
        return comandaService.getComandaById(comenzi.saveAndFlush(comanda).getId());
    }

    public ComandaResponse plus(Long comandaId, Long meniuId) {
        Comanda comanda = comandaDeschisa(comandaId);
        Meniu produs = meniu.findById(meniuId)
                .orElseThrow(() -> eroare(HttpStatus.NOT_FOUND, "Produsul nu exista."));
        if (Boolean.TRUE.equals(produs.getDeleted()) || !Boolean.TRUE.equals(produs.getDisponibil())) {
            throw eroare(HttpStatus.CONFLICT, "Produsul nu este disponibil.");
        }

        actualizeazaStoc(meniuId, true);

        ComandaLinie linie = comanda.getLinii().stream()
                .filter(l -> l.getMeniu().getId().equals(meniuId))
                .filter(l -> l.getObservatii() == null)
                .filter(l -> l.getPretUnitar().compareTo(produs.getPret()) == 0)
                .filter(l -> l.getCotaTva().compareTo(produs.getCotaTva()) == 0)
                .findFirst().orElse(null);
        if (linie != null) {
            linie.setCantitate(linie.getCantitate().add(BigDecimal.ONE));
        } else {
            ComandaLinie noua = new ComandaLinie();
            noua.setComanda(comanda);
            noua.setMeniu(produs);
            noua.setCantitate(BigDecimal.ONE);
            noua.setPretUnitar(produs.getPret());
            noua.setCotaTva(produs.getCotaTva());
            comanda.getLinii().add(linii.save(noua));
        }
        linii.flush();
        return comandaService.getComandaById(comandaId);
    }

    public ComandaResponse minus(Long comandaId, Long meniuId) {
        Comanda comanda = comandaDeschisa(comandaId);
        List<ComandaLinie> candidate = comanda.getLinii().stream()
                .filter(l -> l.getMeniu().getId().equals(meniuId))
                .sorted(Comparator.comparing((ComandaLinie l) -> l.getObservatii() != null)
                        .thenComparing(ComandaLinie::getId, Comparator.reverseOrder()))
                .toList();
        if (candidate.isEmpty()) {
            throw eroare(HttpStatus.CONFLICT, "Produsul nu este pe comanda.");
        }

        // Se poate scade doar o cantitate care nu e deja repartizata pe o factura.
        ComandaLinie linie = candidate.stream()
                .filter(l -> l.getCantitate().subtract(BigDecimal.ONE)
                        .compareTo(liniiCiorne.cantitateRepartizata(l.getId())) >= 0)
                .findFirst()
                .orElseThrow(() -> eroare(HttpStatus.CONFLICT,
                        "Produsul este repartizat pe o factura. Scoate-l intai de pe factura."));

        actualizeazaStoc(meniuId, false);

        BigDecimal ramas = linie.getCantitate().subtract(BigDecimal.ONE);
        if (ramas.signum() > 0) {
            linie.setCantitate(ramas);
        } else {
            comanda.getLinii().remove(linie); // orphanRemoval sterge linia
        }
        linii.flush();
        return comandaService.getComandaById(comandaId);
    }

    private Comanda comandaDeschisa(Long id) {
        Comanda comanda = comenzi.findByIdForUpdate(id)
                .orElseThrow(() -> eroare(HttpStatus.NOT_FOUND, "Comanda nu exista."));
        if (comanda.getStatus() != StatusComanda.deschisa) {
            throw eroare(HttpStatus.CONFLICT, "Comanda nu mai este deschisa.");
        }
        return comanda;
    }

    /** Daca lipseste un ingredient, exceptia anuleaza toata tranzactia. */
    private void actualizeazaStoc(Long meniuId, boolean consum) {
        List<Reteta> reteta = retete.findByMeniu_IdOrderByIdAsc(meniuId).stream()
                // aceeasi ordine de blocare la toate comenzile, ca sa evitam deadlock
                .sorted(Comparator.comparing((Reteta r) -> r.getInventar().getId()))
                .toList();
        for (Reteta r : reteta) {
            Inventar ingredient = inventar.findByIdForUpdate(r.getInventar().getId())
                    .orElseThrow(() -> eroare(HttpStatus.CONFLICT, "Lipseste un ingredient din inventar."));
            BigDecimal cantitate = converteste(r.getCantitate(),
                    r.getUnitateMasura(), ingredient.getUnitateMasura());
            BigDecimal stocNou = consum
                    ? ingredient.getCantitate().subtract(cantitate)
                    : ingredient.getCantitate().add(cantitate);
            if (stocNou.signum() < 0) {
                throw eroare(HttpStatus.CONFLICT, "Stoc insuficient: " + ingredient.getDenumire());
            }
            ingredient.setCantitate(stocNou);
            if (consum) {
                jdbc.update("INSERT INTO Raport_Consum (inventar_id, data_consum, cantitate, unitate_masura) "
                        + "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE cantitate = cantitate + ?",
                        ingredient.getId(), LocalDate.now(), cantitate,
                        ingredient.getUnitateMasura(), cantitate);
            } else {
                jdbc.update("UPDATE Raport_Consum SET cantitate = GREATEST(cantitate - ?, 0) "
                        + "WHERE inventar_id = ? AND data_consum = ?",
                        cantitate, ingredient.getId(), LocalDate.now());
            }
        }
    }

    private static BigDecimal converteste(BigDecimal cantitate, String din, String in) {
        String a = din.trim().toLowerCase();
        String b = in.trim().toLowerCase();
        if (a.equals(b)) return cantitate;
        int puterea = switch (a + ">" + b) {
            case "g>kg", "ml>l" -> -3;
            case "kg>g", "l>ml" -> 3;
            case "cl>l" -> -2;
            default -> throw eroare(HttpStatus.CONFLICT,
                    "Unitati incompatibile in reteta: " + din + " / " + in);
        };
        return cantitate.scaleByPowerOfTen(puterea).setScale(3, RoundingMode.HALF_UP);
    }

    private static ResponseStatusException eroare(HttpStatus status, String mesaj) {
        return new ResponseStatusException(status, mesaj);
    }
}
