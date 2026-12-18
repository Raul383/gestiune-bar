package com.restaurant.handler;

import com.restaurant.model.comanda.ProdusComanda;
import javafx.scene.control.ListView;

public interface MutareProdusStrategy {

    void muta(
            ListView<ProdusComanda> sursa,
            ListView<ProdusComanda> destinatie,
            ProdusComanda produs
    );
}