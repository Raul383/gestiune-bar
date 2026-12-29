
package com.restaurant.app.service;

import com.restaurant.app.dto.ComandaLinieResponse;
import com.restaurant.app.dto.ComandaResponse;
import com.restaurant.app.entity.Comanda;
import com.restaurant.app.entity.Comanda.StatusComanda;
import com.restaurant.app.entity.ComandaLinie;
import com.restaurant.app.entity.Meniu;
import com.restaurant.app.repository.ComandaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class ComandaService {

    private final ComandaRepository comandaRepository;

    public ComandaService(ComandaRepository comandaRepository) {
        this.comandaRepository = comandaRepository;
    }

    @Transactional(readOnly = true)
    public ComandaResponse getComandaById(Long id) {

        Comanda comanda = comandaRepository.findDetaliiById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Comanda cu ID-ul " + id + " nu exista."
                ));

        List<ComandaLinieResponse> produse = new ArrayList<>();

        BigDecimal totalFaraTva = BigDecimal.ZERO;
        BigDecimal totalCuTva = BigDecimal.ZERO;

        for (ComandaLinie linie : comanda.getLinii()) {

            Meniu meniu = linie.getMeniu();

            BigDecimal pretUnitar = linie.getPretUnitar();
            BigDecimal cantitate = linie.getCantitate();
            BigDecimal cotaTva = linie.getCotaTva();

            BigDecimal valoareFaraTva = pretUnitar
                    .multiply(cantitate)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal valoareCuTva = valoareFaraTva
                    .multiply(
                            BigDecimal.ONE.add(
                                    cotaTva.divide(
                                            new BigDecimal("100"),
                                            4,
                                            RoundingMode.HALF_UP
                                    )
                            )
                    )
                    .setScale(2, RoundingMode.HALF_UP);

            produse.add(new ComandaLinieResponse(
                    linie.getId(),
                    meniu.getId(),
                    meniu.getDenumire(),
                    meniu.getCategorie(),
                    cantitate,
                    meniu.getUnitateMasura(),
                    pretUnitar,
                    cotaTva,
                    valoareFaraTva,
                    valoareCuTva,
                    linie.getObservatii()
            ));

            totalFaraTva = totalFaraTva.add(valoareFaraTva);
            totalCuTva = totalCuTva.add(valoareCuTva);
        }

        return new ComandaResponse(
                comanda.getId(),
                comanda.getNumarComanda(),
                comanda.getDataComanda(),
                comanda.getStatus().name(),
                produse,
                totalFaraTva,
                totalCuTva
        );
    }


    // Cautare dupa ID-ul mesei: returneaza comanda deschisa
    @Transactional(readOnly = true)
    public ComandaResponse getComandaActivaByMasaId(Long masaId) {

        return comandaRepository.findComandaActivaByMasaId(
                masaId,
                StatusComanda.deschisa
        )
        .map(this::construiesteComandaResponse)
        .orElse(null);
    }

    // Construirea raspunsului comun pentru ambele metode
    private ComandaResponse construiesteComandaResponse(Comanda comanda) {

        List<ComandaLinieResponse> produse = new ArrayList<>();

        BigDecimal totalFaraTva = BigDecimal.ZERO;
        BigDecimal totalCuTva = BigDecimal.ZERO;

        for (ComandaLinie linie : comanda.getLinii()) {

            Meniu meniu = linie.getMeniu();

            BigDecimal pretUnitar = linie.getPretUnitar();
            BigDecimal cantitate = linie.getCantitate();
            BigDecimal cotaTva = linie.getCotaTva();

            BigDecimal valoareFaraTva = pretUnitar
                    .multiply(cantitate)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal valoareCuTva = valoareFaraTva
                    .multiply(
                            BigDecimal.ONE.add(
                                    cotaTva.divide(
                                            new BigDecimal("100"),
                                            4,
                                            RoundingMode.HALF_UP
                                    )
                            )
                    )
                    .setScale(2, RoundingMode.HALF_UP);

            produse.add(new ComandaLinieResponse(
                    linie.getId(),
                    meniu.getId(),
                    meniu.getDenumire(),
                    meniu.getCategorie(),
                    cantitate,
                    meniu.getUnitateMasura(),
                    pretUnitar,
                    cotaTva,
                    valoareFaraTva,
                    valoareCuTva,
                    linie.getObservatii()
            ));

            totalFaraTva = totalFaraTva.add(valoareFaraTva);
            totalCuTva = totalCuTva.add(valoareCuTva);
        }

        return new ComandaResponse(
                comanda.getId(),
                comanda.getNumarComanda(),
                comanda.getDataComanda(),
                comanda.getStatus().name(),
                produse,
                totalFaraTva,
                totalCuTva
        );
    }

    @Transactional(readOnly = true)
    public boolean areComandaActiva(Long masaId) {
        return comandaRepository.existsByMasaIdAndStatus(
                masaId,
                StatusComanda.deschisa
        );
    }

    @Transactional(readOnly = true)
    public List<Long> getIdMeseCuComenziActive() {
        return comandaRepository.findMeseCuComenziActive(
                StatusComanda.deschisa
        );
    }
}
