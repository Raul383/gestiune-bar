package com.restaurant.dto;

import java.math.BigDecimal;

public record MasaDto(
        Long id,
        String nume,
        BigDecimal latime,
        BigDecimal lungime,
        BigDecimal raza,
        BigDecimal coordX,
        BigDecimal coordY,
        String forma,
        boolean ocupata
) {}