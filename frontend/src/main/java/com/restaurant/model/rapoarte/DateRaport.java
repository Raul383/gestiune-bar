package com.restaurant.model.rapoarte;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DateRaport {
    private TipRaport tip;
    private LocalDate dataDeLa;
    private LocalDate dataPanaLa;
    private List<LinieRaport> linii;
    private BigDecimal totalValoare;

    public DateRaport() {
    }

    public TipRaport getTip() { return tip; }
    public void setTip(TipRaport tip) { this.tip = tip; }
    public LocalDate getDataDeLa() { return dataDeLa; }
    public void setDataDeLa(LocalDate dataDeLa) { this.dataDeLa = dataDeLa; }
    public LocalDate getDataPanaLa() { return dataPanaLa; }
    public void setDataPanaLa(LocalDate dataPanaLa) { this.dataPanaLa = dataPanaLa; }
    public List<LinieRaport> getLinii() { return linii; }
    public void setLinii(List<LinieRaport> linii) { this.linii = linii; }
    public BigDecimal getTotalValoare() { return totalValoare; }
    public void setTotalValoare(BigDecimal totalValoare) { this.totalValoare = totalValoare; }
}
