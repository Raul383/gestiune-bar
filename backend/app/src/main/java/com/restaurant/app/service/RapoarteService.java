package com.restaurant.app.service;

import com.restaurant.app.dto.rapoarte.DateRaport;
import com.restaurant.app.dto.rapoarte.LinieRaport;
import com.restaurant.app.repository.RapoarteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RapoarteService {

    private final RapoarteRepository rapoarteRepository;

    public RapoarteService(RapoarteRepository rapoarteRepository) {
        this.rapoarteRepository = rapoarteRepository;
    }

    public DateRaport getRaport(String tip, LocalDate dataDeLa, LocalDate dataPanaLa) {
        if (dataDeLa.isAfter(dataPanaLa)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Data de inceput trebuie sa fie inaintea datei de sfarsit.");
        }

        // Bonurile folosesc zile de la 05:00 pana la 05:00 in ziua urmatoare.
        LocalDateTime inceput = dataDeLa.atTime(5, 0);
        LocalDateTime sfarsit = dataPanaLa.plusDays(1).atTime(5, 0);
        List<LinieRaport> linii;

        switch (tip) {
            case "VANZARI":
                linii = rapoarteRepository.getVanzari(inceput, sfarsit);
                break;
            case "PRODUSE":
                linii = rapoarteRepository.getProduseVandute(inceput, sfarsit);
                break;
            case "CONSUM":
                linii = rapoarteRepository.getConsum(dataDeLa, dataPanaLa);
                break;
            case "RISIPA":
                linii = rapoarteRepository.getRisipa(dataDeLa, dataPanaLa);
                break;
            default:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tip de raport necunoscut.");
        }

        BigDecimal totalValoare = null;
        if (tip.equals("VANZARI") || tip.equals("PRODUSE")) {
            totalValoare = BigDecimal.ZERO;
            for (LinieRaport linie : linii) {
                totalValoare = totalValoare.add(linie.valoare());
            }
        }

        return new DateRaport(tip, dataDeLa, dataPanaLa, linii, totalValoare);
    }
}
