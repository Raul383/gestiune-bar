package com.restaurant.controller;

import com.restaurant.handler.DragAndDropHandler;
import com.restaurant.model.comanda.ProdusComanda;
import com.restaurant.renderer.comanda.ProdusListCell;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.geometry.Pos;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ComenziController {

    @FXML
    private ListView<ProdusComanda> listaComanda;

    @FXML
    private Label labelTotalComanda;

    @FXML
    private HBox containerFacturi;

    private final DragAndDropHandler dragAndDropHandler =
            new DragAndDropHandler();

    private int numarFacturi = 0;

    @FXML
    public void initialize() {

        listaComanda.setCellFactory(
                list -> new ProdusListCell()
        );

        dragAndDropHandler.configureazaLista(listaComanda);

        configureazaTotal(
                listaComanda.getItems(),
                labelTotalComanda
        );

        // Creăm prima factură
        adaugaFactura();
    }

    public void incarcaProduse(List<Map<String, Object>> produse) {

        listaComanda.getItems().clear();

        for (Map<String, Object> produs : produse) {

            String nume = (String) produs.get("produs");

            Object valoarePret = produs.get("pret");

            BigDecimal pret;

            if (valoarePret instanceof BigDecimal) {
                pret = (BigDecimal) valoarePret;
            } else {
                pret = new BigDecimal(valoarePret.toString());
            }

            listaComanda.getItems().add(
                    new ProdusComanda(nume, pret)
            );
        }
    }

    @FXML
    private void adaugaFactura() {

        numarFacturi++;

        // Lista de produse a facturii
        ObservableList<ProdusComanda> produseFactura =
                FXCollections.observableArrayList();

        // Coloana facturii
        VBox factura = new VBox(10);

        factura.setPrefWidth(220);
        factura.setMinWidth(220);
        factura.setMaxHeight(Double.MAX_VALUE);

        // Titlu
        Label titluFactura =
                new Label("Factura " + numarFacturi);

        // Buton ștergere
        Button btnSterge = new Button("−");
        btnSterge.getStyleClass().add("comenzi-remove-button");

        btnSterge.setOnAction(
                event -> stergeFactura(factura, produseFactura)
        );

        HBox headerFactura = new HBox(10);
        headerFactura.setAlignment(Pos.CENTER_LEFT);

        headerFactura.getChildren().addAll(
                titluFactura,
                btnSterge
        );

        // Lista produselor
        ListView<ProdusComanda> listaFactura =
                new ListView<>(produseFactura);

        listaFactura.setCellFactory(
                list -> new ProdusListCell()
        );

        VBox.setVgrow(listaFactura, Priority.ALWAYS);

        // Total
        Label labelTotal = new Label("Total: 0.00 lei");

        configureazaTotal(produseFactura, labelTotal);

        // Configurăm drag & drop
        dragAndDropHandler.configureazaLista(listaFactura);

        factura.getChildren().addAll(
                headerFactura,
                listaFactura,
                labelTotal
        );

        containerFacturi.getChildren().add(factura);
    }

    private void stergeFactura(
            VBox factura,
            ObservableList<ProdusComanda> produseFactura) {

        // Returnăm produsele în lista comenzii
        listaComanda.getItems().addAll(produseFactura);

        // Golim factura
        produseFactura.clear();

        // Eliminăm coloana
        containerFacturi.getChildren().remove(factura);
    }

    private void configureazaTotal(
            ObservableList<ProdusComanda> produse,
            Label labelTotal) {

        Runnable actualizeaza = () -> {

            BigDecimal total = BigDecimal.ZERO;

            for (ProdusComanda produs : produse) {
                total = total.add(produs.getPret());
            }

            labelTotal.setText(
                    "Total: " + total.toPlainString() + " lei"
            );
        };

        produse.addListener(
                (ListChangeListener<ProdusComanda>) change ->
                        actualizeaza.run()
        );

        actualizeaza.run();
    }
}