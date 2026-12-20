package com.restaurant.model.comanda;

import java.math.BigDecimal;

public class CiornaFacturaLinie {

    private final Long id;
    private final Long comandaLinieId;
    private final String denumireProdus;
    private final BigDecimal cantitate;
    private final BigDecimal pretUnitar;
    private final BigDecimal cotaTva;

    public CiornaFacturaLinie(
            Long id,
            Long comandaLinieId,
            String denumireProdus,
            BigDecimal cantitate,
            BigDecimal pretUnitar,
            BigDecimal cotaTva) {

        this.id = id;
        this.comandaLinieId = comandaLinieId;
        this.denumireProdus = denumireProdus;
        this.cantitate = cantitate;
        this.pretUnitar = pretUnitar;
        this.cotaTva = cotaTva;
    }

    public Long getId() { return id; }
    public Long getComandaLinieId() { return comandaLinieId; }
    public String getDenumireProdus() { return denumireProdus; }
    public BigDecimal getCantitate() { return cantitate; }
    public BigDecimal getPretUnitar() { return pretUnitar; }
    public BigDecimal getCotaTva() { return cotaTva; }
}