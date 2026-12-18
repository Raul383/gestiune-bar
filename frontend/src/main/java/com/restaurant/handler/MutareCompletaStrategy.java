package com.restaurant.handler;

import com.restaurant.model.comanda.ProdusComanda;
import javafx.scene.control.ListView;

import java.math.BigDecimal;

public class MutareCompletaStrategy implements MutareProdusStrategy {

    @Override
    public void muta(
            ListView<ProdusComanda> sursa,
            ListView<ProdusComanda> destinatie,
            ProdusComanda produs) {

        sursa.getItems().remove(produs);

        ProdusComanda produsExistent = null;

        for (ProdusComanda produsDinLista : destinatie.getItems()) {
            if (produsDinLista.getId().equals(produs.getId())) {
                produsExistent = produsDinLista;
                break;
            }
        }

        if (produsExistent != null) {

            BigDecimal cantitateNoua =
                    produsExistent.getCantitate().add(produs.getCantitate());

            ProdusComanda produsActualizat = new ProdusComanda(
                    produsExistent.getId(),
                    produsExistent.getNume(),
                    produsExistent.getPretUnitar(),
                    cantitateNoua
            );

            int index = destinatie.getItems().indexOf(produsExistent);

            destinatie.getItems().set(index, produsActualizat);

        } else {
            destinatie.getItems().add(produs);
        }
    }
}