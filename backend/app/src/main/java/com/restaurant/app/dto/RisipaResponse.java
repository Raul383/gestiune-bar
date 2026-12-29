package com.restaurant.app.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RisipaResponse(
        Long id,
        Long inventarId,
        String inventarDenumire,
        LocalDate dataRisipa,
        BigDecimal cantitate,
        String unitateMasura,
        String inventarUnitateMasura,
        String motiv
) {
}