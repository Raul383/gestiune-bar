package com.restaurant.dto;

import com.restaurant.model.comanda.CiornaFacturaLinie;
import java.math.BigDecimal;

public record CiornaFacturaLinieDto(
    Long id,
    Long comandaLinieId,
    String denumireProdus,
    BigDecimal cantitate,
    BigDecimal pretUnitar,
    BigDecimal cotaTva
) {
    public CiornaFacturaLinie toModel() {
        return new CiornaFacturaLinie(
            id,
            comandaLinieId,
            denumireProdus,
            cantitate,
            pretUnitar,
            cotaTva
        );
    }
}