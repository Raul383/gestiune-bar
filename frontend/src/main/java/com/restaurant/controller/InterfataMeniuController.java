package com.restaurant.controller;

import com.restaurant.api.MeniuApi;
import com.restaurant.model.meniu.MeniuItem;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class InterfataMeniuController {

    @FXML
    private ListView<MeniuItem> lista;

    private MeniuApi meniuApi;
    private String baseUrl;

    public void initializeaza(MeniuApi meniuApi, String baseUrl) {
        this.meniuApi = meniuApi;
        this.baseUrl = baseUrl;
        lista.setCellFactory(l -> new CelulaProdus());
        incarcaMeniu();
    }

    private void incarcaMeniu() {
        meniuApi.loadMeniu()
                .thenAccept(items -> Platform.runLater(() ->
                        lista.getItems().setAll(items)))
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    Platform.runLater(() -> new Alert(Alert.AlertType.ERROR,
                            "Nu s-a putut încărca meniul").show());
                    return null;
                });
    }

    private class CelulaProdus extends ListCell<MeniuItem> {
        private final ImageView poza = new ImageView();
        private final Label denumire = new Label();
        private final Label pret = new Label();
        private final HBox continut;

        CelulaProdus() {
            poza.setFitWidth(80);
            poza.setFitHeight(80);
            poza.setPreserveRatio(true);
            denumire.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
            VBox text = new VBox(4, denumire, pret);
            continut = new HBox(12, poza, text);
            continut.setAlignment(Pos.CENTER_LEFT);
        }

        @Override
        protected void updateItem(MeniuItem item, boolean gol) {
            super.updateItem(item, gol);
            if (gol || item == null) {
                setGraphic(null);
                return;
            }
            denumire.setText(item.getDenumire());
            pret.setText(item.getPret() + " lei");
            poza.setImage(incarcaPoza(item.getImagine()));
            setGraphic(continut);
        }
    }

    private Image incarcaPoza(String numeFisier) {
        if (numeFisier == null || numeFisier.isBlank()) {
            return null; // sau o poză implicită din resources
        }
        // ultimul parametru = true: se încarcă în fundal, interfața nu îngheață
        return new Image(baseUrl + "/images/meniu/" + numeFisier, 80, 80, true, true, true);
    }
}