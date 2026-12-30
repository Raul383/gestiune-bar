
package com.restaurant.handler;

import com.restaurant.model.comanda.ProdusComanda;

import java.util.List;
import java.util.Map;

public class RezultatIncarcareCiorne {

    private final Map<Integer, List<ProdusComanda>> produsePeFacturi;
    private final List<ProdusComanda> produseRamase;
    private final int numarMaximFactura;

    public RezultatIncarcareCiorne(
            Map<Integer, List<ProdusComanda>> produsePeFacturi,
            List<ProdusComanda> produseRamase,
            int numarMaximFactura) {

        this.produsePeFacturi = produsePeFacturi;
        this.produseRamase = produseRamase;
        this.numarMaximFactura = numarMaximFactura;
    }

    public Map<Integer, List<ProdusComanda>> getProdusePeFacturi() {
        return produsePeFacturi;
    }

    public List<ProdusComanda> getProduseRamase() {
        return produseRamase;
    }

    public int getNumarMaximFactura() {
        return numarMaximFactura;
    }
}
