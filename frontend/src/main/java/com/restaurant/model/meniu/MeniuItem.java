package com.restaurant.model.meniu;

import java.math.BigDecimal;

public class MeniuItem {

    private Long id;
    private String denumire;
    private String descriere;
    private String categorie;
    private BigDecimal pret;
    private BigDecimal cotaTva;
    private String unitateMasura;
    private Boolean disponibil;
    private String imagine;

    // Jackson are nevoie de constructor gol
    public MeniuItem() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDenumire() { return denumire; }
    public void setDenumire(String denumire) { this.denumire = denumire; }

    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public BigDecimal getPret() { return pret; }
    public void setPret(BigDecimal pret) { this.pret = pret; }

    public String getImagine() { return imagine; }
    public void setImagine(String imagine) { this.imagine = imagine; }

    public BigDecimal getCotaTva() { return cotaTva; }
    public void setCotaTva(BigDecimal cotaTva) { this.cotaTva = cotaTva; }

    public String getUnitateMasura() { return unitateMasura; }
    public void setUnitateMasura(String unitateMasura) { this.unitateMasura = unitateMasura; }

    public Boolean getDisponibil() { return disponibil; }
    public void setDisponibil(Boolean disponibil) { this.disponibil = disponibil; }
}