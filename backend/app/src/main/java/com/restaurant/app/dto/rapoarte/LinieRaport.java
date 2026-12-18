package com.restaurant.app.dto.rapoarte;

import java.math.BigDecimal;

public record LinieRaport(String denumire, BigDecimal cantitate,
                          String unitateMasura, BigDecimal valoare) {
}
