package com.restaurant.model.facturi;

import java.math.BigDecimal;

public class LinieFactura {
    private String denumireProdus;
    private BigDecimal cantitate;
    private BigDecimal pretUnitar;
    private BigDecimal totalLinie;
    private BigDecimal cotaTva;
    private String mentiuneSpeciala;

    public LinieFactura() {
    }

    public String getDenumireProdus() {
        return denumireProdus;
    }

    public void setDenumireProdus(String denumireProdus) {
        this.denumireProdus = denumireProdus;
    }

    public BigDecimal getCantitate() {
        return cantitate;
    }

    public void setCantitate(BigDecimal cantitate) {
        this.cantitate = cantitate;
    }

    public BigDecimal getPretUnitar() {
        return pretUnitar;
    }

    public void setPretUnitar(BigDecimal pretUnitar) {
        this.pretUnitar = pretUnitar;
    }

    public BigDecimal getTotalLinie() {
        return totalLinie;
    }

    public void setTotalLinie(BigDecimal totalLinie) {
        this.totalLinie = totalLinie;
    }

    public BigDecimal getCotaTva() {
        return cotaTva;
    }

    public void setCotaTva(BigDecimal cotaTva) {
        this.cotaTva = cotaTva;
    }

    public String getMentiuneSpeciala() {
        return mentiuneSpeciala;
    }

    public void setMentiuneSpeciala(String mentiuneSpeciala) {
        this.mentiuneSpeciala = mentiuneSpeciala;
    }
}
