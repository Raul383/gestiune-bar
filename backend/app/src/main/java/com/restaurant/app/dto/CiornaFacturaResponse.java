package com.restaurant.app.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CiornaFacturaResponse(
    Long id,
    Integer numarCiorna,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<CiornaFacturaLinieResponse> linii
) {
}