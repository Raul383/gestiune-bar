package com.restaurant.model.risipa;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RisipaItem {
    private Long id;
    private Long inventarId;
    private String inventarDenumire;
    private LocalDate dataRisipa;
    private BigDecimal cantitate;
    private String unitateMasura;
    private String inventarUnitateMasura;
    private String motiv;

    public RisipaItem() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDate getDataRisipa() {
        return dataRisipa;
    }

    public void setDataRisipa(LocalDate dataRisipa) {
        this.dataRisipa = dataRisipa;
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

    public String getMotiv() {
        return motiv;
    }

    public void setMotiv(String motiv) {
        this.motiv = motiv;
    }
}