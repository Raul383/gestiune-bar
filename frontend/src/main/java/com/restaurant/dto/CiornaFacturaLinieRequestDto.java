package com.restaurant.dto;

import java.math.BigDecimal;

public record CiornaFacturaLinieRequestDto(
        Long comandaLinieId,
        BigDecimal cantitate
) {}