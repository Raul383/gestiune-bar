package com.restaurant.model.comanda;

import java.math.BigDecimal;
import java.util.UUID;

public class ProdusComanda {

    private final String id;
    private final String nume;
    private final BigDecimal pret;

    public ProdusComanda(String nume, BigDecimal pret) {
        this.id = UUID.randomUUID().toString();
        this.nume = nume;
        this.pret = pret;
    }

    public String getId() {
        return id;
    }

    public String getNume() {
        return nume;
    }

    public BigDecimal getPret() {
        return pret;
    }
}