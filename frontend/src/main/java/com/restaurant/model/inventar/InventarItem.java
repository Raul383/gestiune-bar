package com.restaurant.model.inventar;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class InventarItem {
    private Long id;
    private String denumire;
    private String unitateMasura;
    private BigDecimal cantitate;
    private BigDecimal stocMinim;
    private BigDecimal pretAchizitie;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public InventarItem() {
    }

    public InventarItem(String denumire, String unitateMasura, BigDecimal cantitate,
                        BigDecimal stocMinim, BigDecimal pretAchizitie) {
        this.denumire = denumire;
        this.unitateMasura = unitateMasura;
        this.cantitate = cantitate;
        this.stocMinim = stocMinim;
        this.pretAchizitie = pretAchizitie;
    }

    public BigDecimal getValoareTotala() {
        if (cantitate == null || pretAchizitie == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return cantitate.multiply(pretAchizitie).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean esteStocCritic() {
        if (cantitate == null || stocMinim == null) {
            return false;
        }
        return cantitate.compareTo(stocMinim) <= 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDenumire() { return denumire; }
    public void setDenumire(String denumire) { this.denumire = denumire; }

    public String getUnitateMasura() { return unitateMasura; }
    public void setUnitateMasura(String unitateMasura) { this.unitateMasura = unitateMasura; }

    public BigDecimal getCantitate() { return cantitate; }
    public void setCantitate(BigDecimal cantitate) { this.cantitate = cantitate; }

    public BigDecimal getStocMinim() { return stocMinim; }
    public void setStocMinim(BigDecimal stocMinim) { this.stocMinim = stocMinim; }

    public BigDecimal getPretAchizitie() { return pretAchizitie; }
    public void setPretAchizitie(BigDecimal pretAchizitie) { this.pretAchizitie = pretAchizitie; }

    public Boolean getDeleted() { return deleted; }
    public void setDeleted(Boolean deleted) { this.deleted = deleted; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
