package com.restaurant.handler;

import com.restaurant.model.comanda.ProdusComanda;

import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.util.LinkedHashMap;
import java.util.Map;

public class DragAndDropHandler {

    private final Map<ListView<ProdusComanda>,
            ObservableList<ProdusComanda>> liste = new LinkedHashMap<>();

    public void configureazaLista(ListView<ProdusComanda> lista) {

        liste.put(lista, lista.getItems());

        lista.setOnDragDetected(event -> {
            ProdusComanda produs =
                    lista.getSelectionModel().getSelectedItem();

            if (produs == null) {
                return;
            }

            Dragboard dragboard =
                    lista.startDragAndDrop(TransferMode.MOVE);

            ClipboardContent continut = new ClipboardContent();
            continut.putString(produs.getId());

            dragboard.setContent(continut);

            event.consume();
        });

        lista.setOnDragOver(event -> {
            Dragboard dragboard = event.getDragboard();

            if (dragboard.hasString()
                    && gasesteSursa(dragboard.getString()) != null
                    && !contineProdus(lista, dragboard.getString())) {

                event.acceptTransferModes(TransferMode.MOVE);
            }

            event.consume();
        });

        lista.setOnDragDropped(event -> {
            Dragboard dragboard = event.getDragboard();
            boolean succes = false;

            if (dragboard.hasString()) {
                String idProdus = dragboard.getString();

                ListView<ProdusComanda> sursa =
                        gasesteSursa(idProdus);

                if (sursa != null && sursa != lista) {
                    ProdusComanda produs =
                            gasesteProdus(sursa, idProdus);

                    if (produs != null) {
                        sursa.getItems().remove(produs);
                        lista.getItems().add(produs);
                        succes = true;
                    }
                }
            }

            event.setDropCompleted(succes);
            event.consume();
        });
    }

    private ListView<ProdusComanda> gasesteSursa(String idProdus) {
        for (ListView<ProdusComanda> lista : liste.keySet()) {
            if (contineProdus(lista, idProdus)) {
                return lista;
            }
        }

        return null;
    }

    private ProdusComanda gasesteProdus(
            ListView<ProdusComanda> lista,
            String idProdus) {

        for (ProdusComanda produs : lista.getItems()) {
            if (produs.getId().equals(idProdus)) {
                return produs;
            }
        }

        return null;
    }

    private boolean contineProdus(
            ListView<ProdusComanda> lista,
            String idProdus) {

        return gasesteProdus(lista, idProdus) != null;
    }
}