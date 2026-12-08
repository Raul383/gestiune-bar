package com.restaurant.model.dashboard;

import com.restaurant.model.inventar.InventarItem;

import java.math.BigDecimal;
import java.util.List;

public class DateDashboard {

    private BigDecimal totalVanzari;
    private Long numarBonuri;
    private BigDecimal bonMediu;
    private Long comenziDeschise;
    private List<ProdusVandut> produseVandute;
    private List<InventarItem> stocuriDeCompletat;

    public DateDashboard() {
    }

    public BigDecimal getTotalVanzari() {
        return totalVanzari;
    }

    public void setTotalVanzari(BigDecimal totalVanzari) {
        this.totalVanzari = totalVanzari;
    }

    public Long getNumarBonuri() {
        return numarBonuri;
    }

    public void setNumarBonuri(Long numarBonuri) {
        this.numarBonuri = numarBonuri;
    }

    public BigDecimal getBonMediu() {
        return bonMediu;
    }

    public void setBonMediu(BigDecimal bonMediu) {
        this.bonMediu = bonMediu;
    }

    public Long getComenziDeschise() {
        return comenziDeschise;
    }

    public void setComenziDeschise(Long comenziDeschise) {
        this.comenziDeschise = comenziDeschise;
    }

    public List<ProdusVandut> getProduseVandute() {
        return produseVandute;
    }

    public void setProduseVandute(List<ProdusVandut> produseVandute) {
        this.produseVandute = produseVandute;
    }

    public List<InventarItem> getStocuriDeCompletat() {
        return stocuriDeCompletat;
    }

    public void setStocuriDeCompletat(List<InventarItem> stocuriDeCompletat) {
        this.stocuriDeCompletat = stocuriDeCompletat;
    }
}
