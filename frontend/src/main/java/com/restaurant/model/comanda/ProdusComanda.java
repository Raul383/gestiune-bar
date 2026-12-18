package com.restaurant.model.comanda;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

public class ProdusComanda {

    private final String id;
    private final String nume;
    private final BigDecimal pretUnitar;
    private final BigDecimal cantitate;

    // Primește ID-ul existent
    public ProdusComanda(String id, String nume, BigDecimal pretUnitar, BigDecimal cantitate) {
        this.id = id;
        this.nume = nume;
        this.pretUnitar = pretUnitar;
        this.cantitate = cantitate;
    }

    public ProdusComanda(String nume, BigDecimal pretUnitar, BigDecimal cantitate) {
        /*this.id = UUID.randomUUID().toString();
        this.nume = nume;
        this.pretUnitar = pretUnitar;
        this.cantitate = cantitate;*/
        this(UUID.randomUUID().toString(), nume, pretUnitar, cantitate);

    }

    public String getId() {
        return id;
    }

    public String getNume() {
        return nume;
    }

    public BigDecimal getPretUnitar()
    {
        return pretUnitar;
    }

    public BigDecimal getPret() {
        BigDecimal rezultat = pretUnitar.multiply(cantitate);
        rezultat = rezultat.setScale(2, RoundingMode.HALF_UP);
        
        return rezultat;
    }

    public BigDecimal getCantitate(){
        return cantitate;
    }
}