package com.restaurant.model.risipa;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RisipaRequest {
    private Long inventarId;
    private LocalDate dataRisipa;
    private BigDecimal cantitate;
    private String unitateMasura;
    private String motiv;

    public RisipaRequest() {
    }

    public RisipaRequest(Long inventarId, LocalDate dataRisipa, BigDecimal cantitate,
                         String unitateMasura, String motiv) {
        this.inventarId = inventarId;
        this.dataRisipa = dataRisipa;
        this.cantitate = cantitate;
        this.unitateMasura = unitateMasura;
        this.motiv = motiv;
    }

    public Long getInventarId() {
        return inventarId;
    }

    public void setInventarId(Long inventarId) {
        this.inventarId = inventarId;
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

    public String getMotiv() {
        return motiv;
    }

    public void setMotiv(String motiv) {
        this.motiv = motiv;
    }
}