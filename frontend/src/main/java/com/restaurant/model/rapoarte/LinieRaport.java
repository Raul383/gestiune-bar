package com.restaurant.model.rapoarte;

import java.math.BigDecimal;

public class LinieRaport {
    private String denumire;
    private BigDecimal cantitate;
    private String unitateMasura;
    private BigDecimal valoare;

    public LinieRaport() {
    }

    public String getDenumire() { return denumire; }
    public void setDenumire(String denumire) { this.denumire = denumire; }
    public BigDecimal getCantitate() { return cantitate; }
    public void setCantitate(BigDecimal cantitate) { this.cantitate = cantitate; }
    public String getUnitateMasura() { return unitateMasura; }
    public void setUnitateMasura(String unitateMasura) { this.unitateMasura = unitateMasura; }
    public BigDecimal getValoare() { return valoare; }
    public void setValoare(BigDecimal valoare) { this.valoare = valoare; }
}
