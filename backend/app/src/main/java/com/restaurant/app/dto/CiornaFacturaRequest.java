package com.restaurant.app.dto;

import java.math.BigDecimal;
import java.util.List;

public record CiornaFacturaRequest(
    Integer numarCiorna,
    List<CiornaFacturaLinieRequest> linii
) {
    public record CiornaFacturaLinieRequest(
        Long comandaLinieId,
        BigDecimal cantitate
    ) {}
}