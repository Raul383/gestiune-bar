package com.restaurant.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record FacturaRequest(
        Long comandaId,
        String seria,
        String numar,
        LocalDateTime dataPrestarii,
        String vanzatorCui,
        String vanzatorDenumire,
        String vanzatorAdresa,
        String cumparatorCnp,
        String cumparatorDenumire,
        String cumparatorAdresa,
        String metodaPlata,
        List<Linie> linii
) {
    public record Linie(
            String denumireProdus,
            BigDecimal cantitate,
            BigDecimal pretUnitar,
            BigDecimal cotaTva,
            String mentiuneSpeciala
    ) {}
}