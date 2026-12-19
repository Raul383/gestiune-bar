
package com.restaurant.model.comanda;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Comanda {

    private final Long id;
    private final String numarComanda;
    private final LocalDateTime dataComanda;
    private final String status;
    private final List<ProdusComanda> produse;
    private final BigDecimal totalFaraTva;
    private final BigDecimal totalCuTva;

    public Comanda(
            Long id,
            String numarComanda,
            LocalDateTime dataComanda,
            String status,
            List<ProdusComanda> produse,
            BigDecimal totalFaraTva,
            BigDecimal totalCuTva) {

        this.id = id;
        this.numarComanda = numarComanda;
        this.dataComanda = dataComanda;
        this.status = status;
        this.produse = produse;
        this.totalFaraTva = totalFaraTva;
        this.totalCuTva = totalCuTva;
    }

    public Long getId() { return id; }
    public String getNumarComanda() { return numarComanda; }
    public LocalDateTime getDataComanda() { return dataComanda; }
    public String getStatus() { return status; }
    public List<ProdusComanda> getProduse() { return produse; }
    public BigDecimal getTotalFaraTva() { return totalFaraTva; }
    public BigDecimal getTotalCuTva() { return totalCuTva; }
}
