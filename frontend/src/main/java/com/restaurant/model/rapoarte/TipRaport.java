package com.restaurant.model.rapoarte;

public enum TipRaport {
    VANZARI("Vânzări pe zile"),
    PRODUSE("Produse vândute"),
    CONSUM("Consum"),
    RISIPA("Risipă");

    private final String denumire;

    TipRaport(String denumire) {
        this.denumire = denumire;
    }

    public boolean areValoare() {
        return this == VANZARI || this == PRODUSE;
    }

    public boolean areUnitate() {
        return this == CONSUM || this == RISIPA;
    }

    @Override
    public String toString() {
        return denumire;
    }
}
