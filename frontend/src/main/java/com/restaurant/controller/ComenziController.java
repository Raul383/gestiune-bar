package com.restaurant.controller;

import com.restaurant.handler.DragAndDropHandler;
import com.restaurant.model.comanda.ProdusComanda;
import com.restaurant.renderer.comanda.ProdusListCell;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import javafx.application.Platform;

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

    private Scene scenaMese;

    @FXML
    public void initialize() {

        System.out.println("Java runtime: " +
        System.getProperty("java.version"));

        System.out.println("Java home: " +
        System.getProperty("java.home"));

        listaComanda.setCellFactory(
                list -> new ProdusListCell()
        );

        dragAndDropHandler.configureazaLista(listaComanda);

        configureazaTotal(
                listaComanda.getItems(),
                labelTotalComanda
        );

        listaComanda.setMinWidth(1);
        listaComanda.setMinHeight(1);

        Platform.runLater(() -> {
            afiseazaDimensiuni("DUPA PRIMUL PULSE");


    BorderPane root = (BorderPane) listaComanda
            .getScene()
            .getRoot();

    System.out.println("\n========== TOP ==========");
    verificaNoduriZero((javafx.scene.Parent) root.getTop());

    System.out.println("\n========== CENTER ==========");
    verificaNoduriZero((javafx.scene.Parent) root.getCenter());

            Platform.runLater(() -> {
                afiseazaDimensiuni("DUPA AL DOILEA PULSE");
            });
        });

        Platform.runLater(() -> afiseazaDimensiuni("COMENZI - INITIALIZARE"));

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


    private void verificaNoduriZero(javafx.scene.Parent parinte) {

        for (javafx.scene.Node nod : parinte.getChildrenUnmodifiable()) {

            if (nod.getBoundsInLocal().getWidth() <= 0
                    || nod.getBoundsInLocal().getHeight() <= 0) {

                System.out.println(
                    "NOD CU DIMENSIUNE ZERO: "
                    + nod.getClass().getSimpleName()
                    + " | id=" + nod.getId()
                    + " | width=" + nod.getBoundsInLocal().getWidth()
                    + " | height=" + nod.getBoundsInLocal().getHeight()
                    + " | visible=" + nod.isVisible()
                    + " | managed=" + nod.isManaged()
                    + " | effect=" + nod.getEffect()
                );
            }

            if (nod instanceof javafx.scene.Parent copil) {
                verificaNoduriZero(copil);
            }
        }
    }


    public void setScenaMese(Scene scenaMese) {
        this.scenaMese = scenaMese;
    }

    @FXML
    private void inapoiLaMese() {

        System.out.println("ÎNAPOI:");
        System.out.println("Controller: " + System.identityHashCode(this));
        System.out.println("Scena: " + scenaMese);

        if (scenaMese == null) {
            return;
        }

        Stage stage = (Stage) listaComanda.getScene().getWindow();


        // Reținem dimensiunile ferestrei actuale
        double latime = stage.getWidth();
        double inaltime = stage.getHeight();

        afiseazaDimensiuni("COMENZI - INAINTE DE IESIRE");

        stage.setScene(scenaMese);

        stage.setWidth(latime);
        stage.setHeight(inaltime);

    }


private void afiseazaDimensiuni(String moment) {
    System.out.println("\n===== " + moment + " =====");

    System.out.println("Scene: " + listaComanda.getScene().getWidth()
            + " x " + listaComanda.getScene().getHeight());

    System.out.println("Root: " + listaComanda.getScene()
            .getRoot().getBoundsInLocal());

    System.out.println("Lista comanda: " + listaComanda.getWidth()
            + " x " + listaComanda.getHeight());

    System.out.println("Container facturi: "
            + containerFacturi.getWidth()
            + " x " + containerFacturi.getHeight());
}

}