package com.restaurant.app.dto;

import java.math.BigDecimal;

public record RetetaResponse(
        Long id,
        Long meniuId,
        String meniuDenumire,
        Long inventarId,
        String inventarDenumire,
        BigDecimal cantitate,
        String unitateMasura,
        String inventarUnitateMasura,
        String observatii
) {
}