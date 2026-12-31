package com.restaurant.handler;

import com.restaurant.model.comanda.ProdusComanda;

import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.util.LinkedHashMap;
import java.util.Map;

public class DragAndDropHandler {

    private ToggleButton toggleSplit;

    private ListView<ProdusComanda> listaSursaCurenta;

    private final Map<ListView<ProdusComanda>,
            ObservableList<ProdusComanda>> liste = new LinkedHashMap<>();

    private final MutareProdusStrategy mutareCompleta =
            new MutareCompletaStrategy();

    private final MutareProdusStrategy mutarePartiala =
            new MutarePartialaStrategy();

    public void configureazaLista(ListView<ProdusComanda> lista) {

        liste.put(lista, lista.getItems());

        configureazaDragDetected(lista);
        configureazaDragOver(lista);
        configureazaDragDropped(lista);
    }

    private void configureazaDragDetected(ListView<ProdusComanda> lista) {

        lista.setOnDragDetected(event -> {

            ProdusComanda produs =
                    lista.getSelectionModel().getSelectedItem();

            if (produs == null) {
                return;
            }

            // Reținem lista reală din care începe tragerea
            listaSursaCurenta = lista;

            Dragboard dragboard =
                    lista.startDragAndDrop(TransferMode.MOVE);

            ClipboardContent continut = new ClipboardContent();
            continut.putString(produs.getId());

            dragboard.setContent(continut);

            event.consume();
        });
    }

    private void configureazaDragOver(ListView<ProdusComanda> lista) {

        lista.setOnDragOver(event -> {

            Dragboard dragboard = event.getDragboard();

            if (dragboard.hasString()
                    && listaSursaCurenta != null
                    && listaSursaCurenta != lista) {

                event.acceptTransferModes(TransferMode.MOVE);
            }

            event.consume();
        });
    }
        
    private void configureazaDragDropped(ListView<ProdusComanda> lista) {

        lista.setOnDragDropped(event -> {

            Dragboard dragboard = event.getDragboard();
            boolean succes = false;

            if (dragboard.hasString()
                    && listaSursaCurenta != null
                    && listaSursaCurenta != lista) {

                String idProdus = dragboard.getString();

                ListView<ProdusComanda> sursa = listaSursaCurenta;

                ProdusComanda produs = gasesteProdus(sursa, idProdus);

                if (produs != null) {

                    MutareProdusStrategy strategie =
                            toggleSplit != null && toggleSplit.isSelected()
                                    ? mutarePartiala
                                    : mutareCompleta;

                    strategie.muta(sursa, lista, produs);

                    succes = true;
                }
            }

            event.setDropCompleted(succes);
            listaSursaCurenta = null;

            event.consume();
        });
    }
/* 
    private ListView<ProdusComanda> gasesteSursa(String idProdus) {

        for (ListView<ProdusComanda> lista : liste.keySet()) {

            if (contineProdus(lista, idProdus)) {
                return lista;
            }
        }

        return null;
    }
*/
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
/*
    private boolean contineProdus(
            ListView<ProdusComanda> lista,
            String idProdus) {

        return gasesteProdus(lista, idProdus) != null;
    }
*/
    public void setToggleSplit(ToggleButton toggleSplit) {
        this.toggleSplit = toggleSplit;
    }
}