package com.restaurant.dto;

import com.restaurant.model.comanda.CiornaFactura;
import com.restaurant.model.comanda.CiornaFacturaLinie;
import java.time.LocalDateTime;
import java.util.List;

public record CiornaFacturaDto(
    Long id,
    Integer numarCiorna,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<CiornaFacturaLinieDto> linii
) {
    public CiornaFactura toModel() {
        List<CiornaFacturaLinie> liniiModel = linii.stream()
            .map(CiornaFacturaLinieDto::toModel)
            .toList();

        return new CiornaFactura(
            id,
            numarCiorna,
            createdAt,
            updatedAt,
            liniiModel
        );
    }
}