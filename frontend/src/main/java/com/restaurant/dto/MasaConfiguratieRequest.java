package com.restaurant.dto;

import java.math.BigDecimal;

public record MasaConfiguratieRequest(
        Long id,
        String forma,
        BigDecimal coordX,
        BigDecimal coordY,
        BigDecimal latime,
        BigDecimal lungime,
        BigDecimal raza
) {}