package com.restaurant.dto;

import java.math.BigDecimal;

import com.restaurant.model.comanda.ProdusComanda;

public record ComandaLinieDto(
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
) {

    public ProdusComanda toModel() {

        return new ProdusComanda(
                String.valueOf(id),
                meniuId,
                denumire,
                categorie,
                cantitate,
                unitateMasura,
                pretUnitar,
                cotaTva,
                valoareFaraTva,
                valoareCuTva,
                observatii
        );
    }

}
