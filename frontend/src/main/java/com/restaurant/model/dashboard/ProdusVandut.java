package com.restaurant.model.dashboard;

import java.math.BigDecimal;

public class ProdusVandut {

    private String denumire;
    private BigDecimal cantitate;
    private BigDecimal valoare;

    public ProdusVandut() {
    }

    public String getDenumire() {
        return denumire;
    }

    public void setDenumire(String denumire) {
        this.denumire = denumire;
    }

    public BigDecimal getCantitate() {
        return cantitate;
    }

    public void setCantitate(BigDecimal cantitate) {
        this.cantitate = cantitate;
    }

    public BigDecimal getValoare() {
        return valoare;
    }

    public void setValoare(BigDecimal valoare) {
        this.valoare = valoare;
    }
}
