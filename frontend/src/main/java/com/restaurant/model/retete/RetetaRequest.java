package com.restaurant.model.retete;

import java.math.BigDecimal;

public class RetetaRequest {
    private Long meniuId;
    private Long inventarId;
    private BigDecimal cantitate;
    private String unitateMasura;
    private String observatii;

    public RetetaRequest() {
    }

    public RetetaRequest(Long meniuId, Long inventarId, BigDecimal cantitate,
                         String unitateMasura, String observatii) {
        this.meniuId = meniuId;
        this.inventarId = inventarId;
        this.cantitate = cantitate;
        this.unitateMasura = unitateMasura;
        this.observatii = observatii;
    }

    public Long getMeniuId() {
        return meniuId;
    }

    public void setMeniuId(Long meniuId) {
        this.meniuId = meniuId;
    }

    public Long getInventarId() {
        return inventarId;
    }

    public void setInventarId(Long inventarId) {
        this.inventarId = inventarId;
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

    public String getObservatii() {
        return observatii;
    }

    public void setObservatii(String observatii) {
        this.observatii = observatii;
    }
}