package com.restaurant.app.dto.rapoarte;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DateRaport(String tip, LocalDate dataDeLa, LocalDate dataPanaLa,
                         List<LinieRaport> linii, BigDecimal totalValoare) {
}
