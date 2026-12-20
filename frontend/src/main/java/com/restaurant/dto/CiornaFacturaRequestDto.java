package com.restaurant.dto;

import java.util.List;

public record CiornaFacturaRequestDto(
        Integer numarCiorna,
        List<CiornaFacturaLinieRequestDto> linii
) {}