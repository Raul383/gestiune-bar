
package com.restaurant.app.dto;

import java.math.BigDecimal;

public record ComandaLinieResponse(
        Long id,
        Long meniuId,
        String denumire,
        String categorie,
        BigDecimal cantitate,
        String unitateMasura,
        BigDecimal pretUnitar,
        BigDecimal cotaTva,
        BigDecimal valoareFaraTva,
        BigDecimal valoareCuTva,
        String observatii
) {}
