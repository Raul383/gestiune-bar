
package com.restaurant.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ComandaResponse(
        Long id,
        String numarComanda,
        LocalDateTime dataComanda,
        String status,
        List<ComandaLinieResponse> produse,
        BigDecimal totalFaraTva,
        BigDecimal totalCuTva
) {}
