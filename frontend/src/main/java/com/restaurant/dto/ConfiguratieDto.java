package com.restaurant.dto;

import java.math.BigDecimal;

public record ConfiguratieDto(
        Long id,
        BigDecimal lungime,
        BigDecimal inaltime
) {}