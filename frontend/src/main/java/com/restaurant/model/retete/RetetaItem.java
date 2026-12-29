package com.restaurant.model.retete;

import java.math.BigDecimal;

public class RetetaItem {
    private Long id;
    private Long meniuId;
    private String meniuDenumire;
    private Long inventarId;
    private String inventarDenumire;
    private BigDecimal cantitate;
    private String unitateMasura;
    private String inventarUnitateMasura;
    private String observatii;

    public RetetaItem() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMeniuId() {
        return meniuId;
    }

    public void setMeniuId(Long meniuId) {
        this.meniuId = meniuId;
    }

    public String getMeniuDenumire() {
        return meniuDenumire;
    }

    public void setMeniuDenumire(String meniuDenumire) {
        this.meniuDenumire = meniuDenumire;
    }

    public Long getInventarId() {
        return inventarId;
    }

    public void setInventarId(Long inventarId) {
        this.inventarId = inventarId;
    }

    public String getInventarDenumire() {
        return inventarDenumire;
    }

    public void setInventarDenumire(String inventarDenumire) {
        this.inventarDenumire = inventarDenumire;
    }

    public BigDecimal getCantitate() {
        return cantitate;
    }

    public void setCantitate(BigDecimal cantitate) {
        this.cantitate = cantitate;
    }

    public String getUnitateMasura() {
        return unitateMasura;
    }

    public void setUnitateMasura(String unitateMasura) {
        this.unitateMasura = unitateMasura;
    }

    public String getInventarUnitateMasura() {
        return inventarUnitateMasura;
    }

    public void setInventarUnitateMasura(String inventarUnitateMasura) {
        this.inventarUnitateMasura = inventarUnitateMasura;
    }

    public String getObservatii() {
        return observatii;
    }

    public void setObservatii(String observatii) {
        this.observatii = observatii;
    }
}