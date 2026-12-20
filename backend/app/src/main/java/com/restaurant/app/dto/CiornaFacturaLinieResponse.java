package com.restaurant.app.dto;

import java.math.BigDecimal;

public record CiornaFacturaLinieResponse(
    Long id,
    Long comandaLinieId,
    String denumireProdus,
    BigDecimal cantitate,
    BigDecimal pretUnitar,
    BigDecimal cotaTva
) {
}