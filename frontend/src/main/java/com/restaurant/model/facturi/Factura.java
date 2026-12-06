package com.restaurant.model.facturi;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

// modelul de facturi
public class Factura {
    private Long id;
    private Long comandaId;
    private String seria;
    private String numar;
    private LocalDateTime dataEmiterii;
    private LocalDateTime dataPrestarii;
    private String vanzatorCui;
    private String cumparatorCnp;
    private String metodaPlata;
    private String vanzatorDenumire;
    private String vanzatorAdresa;
    private String cumparatorDenumire;
    private String cumparatorAdresa;
    private BigDecimal totalFaraTva;
    private BigDecimal totalTva;
    private BigDecimal totalPlata;
    private List<LinieFactura> linii;

    public Factura() {
    }

    public Factura(
            Long id,
            Long comandaId,
            String seria,
            String numar,
            LocalDateTime dataEmiterii,
            LocalDateTime dataPrestarii,
            String vanzatorCui,
            String cumparatorCnp,
            String metodaPlata,
            String vanzatorDenumire,
            String vanzatorAdresa,
            String cumparatorDenumire,
            String cumparatorAdresa,
            BigDecimal totalFaraTva,
            BigDecimal totalTva,
            BigDecimal totalPlata) {
        this.id = id;
        this.comandaId = comandaId;
        this.seria = seria;
        this.numar = numar;
        this.dataEmiterii = dataEmiterii;
        this.dataPrestarii = dataPrestarii;
        this.vanzatorCui = vanzatorCui;
        this.cumparatorCnp = cumparatorCnp;
        this.metodaPlata = metodaPlata;
        this.vanzatorDenumire = vanzatorDenumire;
        this.vanzatorAdresa = vanzatorAdresa;
        this.cumparatorDenumire = cumparatorDenumire;
        this.cumparatorAdresa = cumparatorAdresa;
        this.totalFaraTva = totalFaraTva;
        this.totalTva = totalTva;
        this.totalPlata = totalPlata;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getComandaId() {
        return comandaId;
    }

    public void setComandaId(Long comandaId) {
        this.comandaId = comandaId;
    }

    public String getSeria() {
        return seria;
    }

    public void setSeria(String seria) {
        this.seria = seria;
    }

    public String getNumar() {
        return numar;
    }

    public void setNumar(String numar) {
        this.numar = numar;
    }

    public LocalDateTime getDataEmiterii() {
        return dataEmiterii;
    }

    public void setDataEmiterii(LocalDateTime dataEmiterii) {
        this.dataEmiterii = dataEmiterii;
    }

    @JsonIgnore
    public LocalDate getData() {
        if (dataEmiterii == null) {
            return null;
        }
        return dataEmiterii.toLocalDate();
    }

    @JsonIgnore
    public LocalTime getOra() {
        if (dataEmiterii == null) {
            return null;
        }
        return dataEmiterii.toLocalTime();
    }

    public LocalDateTime getDataPrestarii() {
        return dataPrestarii;
    }

    public void setDataPrestarii(LocalDateTime dataPrestarii) {
        this.dataPrestarii = dataPrestarii;
    }

    public String getVanzatorCui() {
        return vanzatorCui;
    }

    public void setVanzatorCui(String vanzatorCui) {
        this.vanzatorCui = vanzatorCui;
    }

    public String getCumparatorCnp() {
        return cumparatorCnp;
    }

    public void setCumparatorCnp(String cumparatorCnp) {
        this.cumparatorCnp = cumparatorCnp;
    }

    public String getMetodaPlata() {
        return metodaPlata;
    }

    public void setMetodaPlata(String metodaPlata) {
        this.metodaPlata = metodaPlata;
    }

    public String getVanzatorDenumire() {
        return vanzatorDenumire;
    }

    public void setVanzatorDenumire(String vanzatorDenumire) {
        this.vanzatorDenumire = vanzatorDenumire;
    }

    public String getVanzatorAdresa() {
        return vanzatorAdresa;
    }

    public void setVanzatorAdresa(String vanzatorAdresa) {
        this.vanzatorAdresa = vanzatorAdresa;
    }

    public String getCumparatorDenumire() {
        return cumparatorDenumire;
    }

    public void setCumparatorDenumire(String cumparatorDenumire) {
        this.cumparatorDenumire = cumparatorDenumire;
    }

    public String getCumparatorAdresa() {
        return cumparatorAdresa;
    }

    public void setCumparatorAdresa(String cumparatorAdresa) {
        this.cumparatorAdresa = cumparatorAdresa;
    }

    public BigDecimal getTotalFaraTva() {
        return totalFaraTva;
    }

    public void setTotalFaraTva(BigDecimal totalFaraTva) {
        this.totalFaraTva = totalFaraTva;
    }

    public BigDecimal getTotalTva() {
        return totalTva;
    }

    public void setTotalTva(BigDecimal totalTva) {
        this.totalTva = totalTva;
    }

    public BigDecimal getTotalPlata() {
        return totalPlata;
    }

    public void setTotalPlata(BigDecimal totalPlata) {
        this.totalPlata = totalPlata;
    }

    public List<LinieFactura> getLinii() {
        return linii;
    }

    public void setLinii(List<LinieFactura> linii) {
        this.linii = linii;
    }
}
