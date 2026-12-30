package com.restaurant.app.service;

import com.restaurant.app.entity.CiornaFactura;
import com.restaurant.app.entity.CiornaFacturaLinie;
import com.restaurant.app.entity.Comanda;
import com.restaurant.app.entity.Comanda.StatusComanda;
import com.restaurant.app.entity.ComandaLinie;
import com.restaurant.app.entity.Factura;
import com.restaurant.app.repository.FacturiRepository;
import com.restaurant.app.repository.NumerotareFacturaRepository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.app.repository.CiornaFacturaRepository;
import com.restaurant.app.repository.CiornaFacturaLinieRepository;
import com.restaurant.app.repository.ComandaLinieRepository;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.restaurant.app.dto.FacturaRequest;
import com.restaurant.app.entity.LinieFactura;
import com.restaurant.app.entity.NumerotareFactura;
import com.restaurant.app.repository.ComandaRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class FacturiService {

    private final FacturiRepository facturiRepository;
    private final ComandaRepository comandaRepository;

    private final CiornaFacturaRepository ciornaFacturaRepository;
    private final CiornaFacturaLinieRepository ciornaFacturaLinieRepository;
    private final ComandaLinieRepository comandaLinieRepository;

    private final NumerotareFacturaRepository numerotareFacturaRepository;

    @Value("${restaurant.factura.seria}")
    private String seriaFactura;

    @Value("${restaurant.factura.numar-start}")
    private Long numarStart;

    @Value("${restaurant.vanzator.denumire}")
    private String vanzatorDenumire;

    @Value("${restaurant.vanzator.cui}")
    private String vanzatorCui;

    @Value("${restaurant.vanzator.adresa}")
    private String vanzatorAdresa;

    public FacturiService(
            FacturiRepository facturiRepository,
            ComandaRepository comandaRepository,
            CiornaFacturaRepository ciornaFacturaRepository,
            CiornaFacturaLinieRepository ciornaFacturaLinieRepository,
            ComandaLinieRepository comandaLinieRepository,
            NumerotareFacturaRepository numerotareFacturaRepository) {

        this.facturiRepository = facturiRepository;
        this.comandaRepository = comandaRepository;
        this.ciornaFacturaRepository = ciornaFacturaRepository;
        this.ciornaFacturaLinieRepository = ciornaFacturaLinieRepository;
        this.comandaLinieRepository = comandaLinieRepository;
        this.numerotareFacturaRepository = numerotareFacturaRepository;
    }

    public List<Factura> cautaFacturi(String seria, String numar, String client,
                                    LocalDate dataDeLa, LocalDate dataPanaLa) {
        Specification<Factura> spec = (root, query, cb) -> {
            List<Predicate> conditii = new ArrayList<>();

            if (seria != null && !seria.isBlank()) {
                conditii.add(cb.equal(
                        cb.upper(root.get("seria")),
                        seria.trim().toUpperCase(Locale.ROOT)
                ));
            }

            if (numar != null && !numar.isBlank()) {
                conditii.add(cb.like(
                        cb.lower(root.get("numar")),
                        "%" + numar.trim().toLowerCase(Locale.ROOT) + "%"
                ));
            }

            if (client != null && !client.isBlank()) {
                String numeClient = "%" + client.trim().toLowerCase(Locale.ROOT) + "%";
                conditii.add(cb.like(cb.lower(root.get("cumparatorDenumire")), numeClient));
            }

            if (dataDeLa != null) {
                LocalDateTime inceput = dataDeLa.atStartOfDay();
                conditii.add(cb.greaterThanOrEqualTo(root.get("dataEmiterii"), inceput));
            }

            if (dataPanaLa != null) {
                // Include toată ziua selectată, indiferent de ora facturii.
                LocalDate ziuaUrmatoare = dataPanaLa.plusDays(1);
                LocalDateTime sfarsit = ziuaUrmatoare.atStartOfDay();
                conditii.add(cb.lessThan(root.get("dataEmiterii"), sfarsit));
            }

            if (query != null) {
                query.orderBy(cb.desc(root.get("dataEmiterii")), cb.desc(root.get("id")));
            }

            return cb.and(conditii.toArray(new Predicate[0]));
        };

        return facturiRepository.findAll(spec);
    }

    public Factura gasesteDupaId(Long id) {
        Optional<Factura> factura = facturiRepository.findCuLiniiById(id);
        return factura.orElse(null);
    }

    private void valideazaFactura(FacturaRequest request) {

        // Verificăm dacă avem un ID valid pentru comandă
        if (request.comandaId() == null || request.comandaId() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ID-ul comenzii este invalid."
            );
        }

        // Verificăm dacă factura are număr
        if (request.numar() == null || request.numar().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Numărul facturii este obligatoriu."
            );
        }

        // Verificăm dacă factura conține produse
        if (request.linii() == null || request.linii().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Factura trebuie să conțină cel puțin un produs."
            );
        }

        // Verificăm dacă seria și numărul există deja
        String seria = request.seria() == null || request.seria().isBlank()
                ? "REST"
                : request.seria().trim();

        if (facturiRepository.findBySeriaAndNumar(
                seria, request.numar().trim()).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Există deja o factură cu această serie și acest număr."
            );
        }
    }

    private Factura creeazaFactura(FacturaRequest request) {

        // Creăm un obiect nou de tip Factura
        Factura factura = new Factura();

        // Căutăm comanda în baza de date
        factura.setComanda(
                comandaRepository.findById(request.comandaId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Comanda nu există."
                        ))
        );

        factura.setComandaId(request.comandaId());

        // Setăm seria și numărul facturii
        factura.setSeria(
                request.seria() == null || request.seria().isBlank()
                        ? "REST"
                        : request.seria().trim()
        );

        factura.setNumar(request.numar().trim());
        factura.setDataPrestarii(request.dataPrestarii());

        // Setăm informațiile vânzătorului
        factura.setVanzatorCui(request.vanzatorCui());
        factura.setVanzatorDenumire(request.vanzatorDenumire());
        factura.setVanzatorAdresa(request.vanzatorAdresa());

        // Setăm informațiile cumpărătorului
        factura.setCumparatorCnp(
                request.cumparatorCnp() == null
                        ? "0000000000000"
                        : request.cumparatorCnp()
        );

        factura.setCumparatorDenumire(
                request.cumparatorDenumire() == null
                        ? "Client Restaurant"
                        : request.cumparatorDenumire()
        );

        factura.setCumparatorAdresa(
                request.cumparatorAdresa() == null
                        ? ""
                        : request.cumparatorAdresa()
        );

        // Setăm metoda de plată
        factura.setMetodaPlata(
                request.metodaPlata() == null
                        ? "ZZZ"
                        : request.metodaPlata()
        );

        return factura;
    }

    private void valideazaLinie(FacturaRequest.Linie linie) {

        // Verificăm dacă produsul are o denumire
        if (linie == null || linie.denumireProdus() == null
                || linie.denumireProdus().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Denumirea produsului este obligatorie."
            );
        }

        // Verificăm cantitatea
        if (linie.cantitate() == null
                || linie.cantitate().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cantitatea trebuie să fie mai mare decât zero."
            );
        }

        // Verificăm prețul unitar
        if (linie.pretUnitar() == null
                || linie.pretUnitar().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Prețul unitar nu poate fi negativ."
            );
        }

        // Verificăm cota de TVA
        if (linie.cotaTva() == null
                || linie.cotaTva().compareTo(BigDecimal.ZERO) < 0
                || linie.cotaTva().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cota TVA trebuie să fie între 0 și 100."
            );
        }
    }

    private LinieFactura creeazaLinieFactura(
            Factura factura,
            FacturaRequest.Linie linie,
            int numarLinie) {

        valideazaLinie(linie);

        LinieFactura linieFactura = new LinieFactura();

        // Asociem produsul cu factura și comanda
        linieFactura.setFactura(factura);
        linieFactura.setIdComanda(factura.getComanda().getId());
        linieFactura.setNumarLinie(numarLinie);

        // Completăm informațiile produsului
        linieFactura.setDenumireProdus(linie.denumireProdus());
        linieFactura.setCantitate(linie.cantitate());
        linieFactura.setPretUnitar(linie.pretUnitar());
        linieFactura.setCotaTva(linie.cotaTva());
        linieFactura.setMentiuneSpeciala(linie.mentiuneSpeciala());

        // Calculăm valoarea fără TVA
        BigDecimal valoareFaraTva = linie.cantitate()
                .multiply(linie.pretUnitar())
                .setScale(2, RoundingMode.HALF_UP);

        // Calculăm valoarea TVA
        BigDecimal valoareTva = valoareFaraTva
                .multiply(linie.cotaTva())
                .movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP);

        // Calculăm totalul liniei
        BigDecimal totalLinie = valoareFaraTva.add(valoareTva);

        linieFactura.setValoareFaraTva(valoareFaraTva);
        linieFactura.setValoareTva(valoareTva);
        linieFactura.setTotalLinie(totalLinie);

        return linieFactura;
    }

    @Transactional
    public Factura salveazaFactura(FacturaRequest request) {
        valideazaFactura(request);

        Factura factura = creeazaFactura(request);
        adaugaLiniiSiCalculeazaTotaluri(factura, request.linii());

        return facturiRepository.save(factura);
    }

    private String genereazaNumarFactura() {
        NumerotareFactura numerotare = numerotareFacturaRepository
                .findBySeriaForUpdate(seriaFactura)
                .orElseThrow(() -> new IllegalStateException(
                        "Numerotarea facturilor nu este inițializată pentru seria "
                                + seriaFactura
                ));

        long numarNou = numerotare.getUltimulNumar() + 1;
        numerotare.setUltimulNumar(numarNou);

        numerotareFacturaRepository.save(numerotare);

        return String.valueOf(numarNou);
    }

    private void verificaRepartizareaCompleta(Long comandaId) {
        List<ComandaLinie> liniiComanda =
                comandaLinieRepository.findByComandaIdWithMeniu(comandaId);

        for (ComandaLinie linie : liniiComanda) {
            BigDecimal cantitateRepartizata =
                    ciornaFacturaLinieRepository.cantitateRepartizata(linie.getId());

            if (cantitateRepartizata.compareTo(linie.getCantitate()) != 0) {
                throw new IllegalStateException(
                        "Nu toate produsele au fost repartizate în facturi."
                );
            }
        }
    }

    private List<Factura> creeazaFacturiDinCiorne(
            Comanda comanda,
            List<CiornaFactura> ciorne) {

        List<Factura> facturi = new ArrayList<>();

        for (CiornaFactura ciorna : ciorne) {

            // Ignorăm ciornele fără produse.
            if (ciorna.getLinii() == null || ciorna.getLinii().isEmpty()) {
                continue;
            }

            Factura factura = new Factura();

            factura.setComanda(comanda);
            factura.setSeria(seriaFactura);
            factura.setNumar(genereazaNumarFactura());
            factura.setDataPrestarii(LocalDateTime.now());

            factura.setVanzatorDenumire(vanzatorDenumire);
            factura.setVanzatorCui(vanzatorCui);
            factura.setVanzatorAdresa(vanzatorAdresa);

            factura.setCumparatorCnp("0000000000000");
            factura.setCumparatorDenumire("Client Restaurant");
            factura.setCumparatorAdresa(" ");

            factura.setMetodaPlata("ZZZ");

            // Transformăm liniile ciornei în linii pentru factura definitivă.
            List<FacturaRequest.Linie> liniiRequest = ciorna.getLinii().stream()
                    .map(linie -> new FacturaRequest.Linie(
                            linie.getDenumireProdus(),
                            linie.getCantitate(),
                            linie.getPretUnitar(),
                            linie.getCotaTva(),
                            null
                    ))
                    .toList();

            // Creăm liniile și calculăm totalurile folosind logica existentă.
            adaugaLiniiSiCalculeazaTotaluri(factura, liniiRequest);

            facturi.add(factura);
        }

        return facturi;
    }

    private void adaugaLiniiSiCalculeazaTotaluri(
        Factura factura,
        List<FacturaRequest.Linie> linii) {

        BigDecimal totalFaraTva = BigDecimal.ZERO;
        BigDecimal totalTva = BigDecimal.ZERO;
        BigDecimal totalPlata = BigDecimal.ZERO;

        int numarLinie = 1;

        for (FacturaRequest.Linie linie : linii) {

            LinieFactura linieFactura = creeazaLinieFactura(
                    factura,
                    linie,
                    numarLinie++
            );

            factura.getLinii().add(linieFactura);

            totalFaraTva = totalFaraTva.add(linieFactura.getValoareFaraTva());
            totalTva = totalTva.add(linieFactura.getValoareTva());
            totalPlata = totalPlata.add(linieFactura.getTotalLinie());
        }

        factura.setTotalFaraTva(totalFaraTva);
        factura.setTotalTva(totalTva);
        factura.setTotalPlata(totalPlata);
    }

    @Transactional
    public List<Factura> finalizeazaComanda(Long comandaId) {

        // Blocăm comanda pentru a preveni finalizări simultane.
        Comanda comanda = comandaRepository.findByIdForUpdate(comandaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Comanda nu a fost găsită."
                ));

        if (comanda.getStatus() != StatusComanda.deschisa) {
            throw new IllegalStateException("Comanda nu mai este deschisă.");
        }

        // Verificăm dacă toate produsele au fost repartizate.
        verificaRepartizareaCompleta(comandaId);

        // Încărcăm ciornele salvate.
        List<CiornaFactura> ciorne =
                ciornaFacturaRepository.findByComandaIdOrderByNumarCiornaAsc(comandaId);

        // Construim facturile definitive.
        List<Factura> facturi = creeazaFacturiDinCiorne(comanda, ciorne);

        if (facturi.isEmpty()) {
            throw new IllegalStateException("Nu există facturi cu produse de salvat.");
        }

        // Salvăm toate facturile.
        List<Factura> facturiSalvate = facturiRepository.saveAll(facturi);

        // Ștergem ciornele după salvarea facturilor.
        ciornaFacturaRepository.deleteByComandaId(comandaId);

        // Închidem comanda.
        comanda.setStatus(StatusComanda.inchisa);
        comandaRepository.save(comanda);

        return facturiSalvate;
    }
}
