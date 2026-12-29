package com.restaurant.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ObstacolDto(
        Long id,
        BigDecimal latime,
        BigDecimal lungime,
        BigDecimal raza,
        BigDecimal coordX,
        BigDecimal coordY,
        String forma
) {}