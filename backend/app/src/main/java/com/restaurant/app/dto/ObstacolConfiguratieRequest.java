package com.restaurant.app.dto;

import java.math.BigDecimal;

public record ObstacolConfiguratieRequest(
        Long id,
        String forma,
        BigDecimal coordX,
        BigDecimal coordY,
        BigDecimal latime,
        BigDecimal lungime,
        BigDecimal raza
) {}