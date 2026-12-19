package com.restaurant.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.restaurant.model.comanda.ProdusComanda;
import com.restaurant.model.comanda.Comanda;

public record ComandaDto(
        Long id,
        String numarComanda,
        LocalDateTime dataComanda,
        String status,
        List<ComandaLinieDto> produse,
        BigDecimal totalFaraTva,
        BigDecimal totalCuTva
) {


    public Comanda toModel() {

        List<ProdusComanda> produseModel = produse.stream()
                .map(ComandaLinieDto::toModel)
                .collect(Collectors.toList());

        return new Comanda(
                id,
                numarComanda,
                dataComanda,
                status,
                produseModel,
                totalFaraTva,
                totalCuTva
        );
    }
}
