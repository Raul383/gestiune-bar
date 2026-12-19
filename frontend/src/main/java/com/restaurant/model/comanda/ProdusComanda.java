package com.restaurant.model.comanda;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public class ProdusComanda {

    private final String id;
    private final Long meniuId;
    private final String nume;
    private final String categorie;
    private final String unitateMasura;
    private final BigDecimal pretUnitar;
    private final BigDecimal cantitate;
    private final BigDecimal cotaTva;
    private final BigDecimal valoareFaraTva;
    private final BigDecimal valoareCuTva;
    private final String observatii;

    // Primește ID-ul existent
    public ProdusComanda(String id,
            Long meniuId,
            String nume,
            String categorie,
            BigDecimal cantitate,
            String unitateMasura,
            BigDecimal pretUnitar,
            BigDecimal cotaTva,
            BigDecimal valoareFaraTva,
            BigDecimal valoareCuTva,
            String observatii) {

        this.id = id;
        this.meniuId = meniuId;
        this.nume = nume;
        this.categorie = categorie;
        this.cantitate = cantitate;
        this.unitateMasura = unitateMasura;
        this.pretUnitar = pretUnitar;
        this.cotaTva = cotaTva;
        this.valoareFaraTva = valoareFaraTva;
        this.valoareCuTva = valoareCuTva;
        this.observatii = observatii;
    }

    public ProdusComanda(
            String id,
            String nume,
            BigDecimal pretUnitar,
            BigDecimal cantitate) {

        this(id, null, nume, null, cantitate, null,
                pretUnitar, null, null, null, null);
    }

    public ProdusComanda(String nume, BigDecimal pretUnitar, BigDecimal cantitate) {
        this(UUID.randomUUID().toString(), nume, pretUnitar, cantitate);
    }

    public String getId() {
        return id;
    }

    public Long getMeniuId() { 
        return meniuId; 
    }

    public String getCategorie() { return categorie; }
    
    public BigDecimal getCantitate() { return cantitate; }
    
    public String getUnitateMasura() { return unitateMasura; }

    public String getNume() {
        return nume;
    }

    public BigDecimal getPretUnitar()
    {
        return pretUnitar;
    }

    public BigDecimal getCotaTva() { return cotaTva; }

    public BigDecimal getValoareFaraTva() { return valoareFaraTva; }

    public BigDecimal getValoareCuTva() { return valoareCuTva; }
    
    public String getObservatii() { return observatii; }

    public BigDecimal getPret() {
        BigDecimal rezultat = pretUnitar.multiply(cantitate);
        rezultat = rezultat.setScale(2, RoundingMode.HALF_UP);
        
        return rezultat;
    }

}