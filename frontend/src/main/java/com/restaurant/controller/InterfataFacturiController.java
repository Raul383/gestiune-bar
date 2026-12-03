package com.restaurant.controller;

import com.restaurant.App;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.restaurant.api.FacturiApi;
import com.restaurant.model.facturi.Factura;
import com.restaurant.model.facturi.FiltreFacturi;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;


public class InterfataFacturiController {

    @FXML private TextField seriaField;
    @FXML private TextField numarField;
    @FXML private TextField clientField;
    @FXML private DatePicker dataDeLaField;
    @FXML private DatePicker dataPanaLaField;
    @FXML private TableView<Factura> facturiTable;
    @FXML private Button btnRefresh;
    @FXML private Button btnAddFilter;
    @FXML private Button btnClearFilter;
    @FXML private Label statusLabel;

    private FacturiApi facturiApi;
    private List<Factura> listaFacturi = new ArrayList<>();
    private final FiltreFacturi filtreFacturi = new FiltreFacturi();

    // App transmite dependențele după ce FXMLLoader a creat câmpurile interfeței.
    public void initializeaza(FacturiApi facturiApi) {
        this.facturiApi = facturiApi;
    }

    @FXML
    private void refresh() {
        seteazaIncarcare(true);
        statusLabel.setText("Se încarcă facturile…");

        CompletableFuture<List<Factura>> cerere = facturiApi.getFacturi(filtreFacturi);

        // Cererea rulează în fundal; tabelul se actualizează pe firul JavaFX.
        cerere.whenComplete((listaCeruta, eroare) -> {
            Platform.runLater(() -> {
                primesteFacturi(listaCeruta, eroare);
            });
        });
    }

    private void primesteFacturi(List<Factura> listaCeruta, Throwable eroare) {
        seteazaIncarcare(false);

        if (eroare != null) {
            statusLabel.setText("Facturile nu au putut fi încărcate. Verifică serverul și reîncearcă.");
            return;
        }
        if (listaCeruta == null) {
            statusLabel.setText("Serverul nu a returnat o listă de facturi.");
            return;
        }

        listaFacturi = listaCeruta;
        facturiTable.getItems().setAll(listaFacturi);
        statusLabel.setText("Facturi afișate: " + listaFacturi.size());
    }

    private void seteazaIncarcare(boolean seIncarca) {
        btnRefresh.setDisable(seIncarca);
        btnAddFilter.setDisable(seIncarca);
        btnClearFilter.setDisable(seIncarca);
    }

    @FXML
    private void backToDashboard() throws IOException {
        App.setRoot("Dashboard");
    }

    @FXML
    private void clearFilter() {
        filtreFacturi.clear();
        seriaField.clear();
        numarField.clear();
        clientField.clear();
        dataDeLaField.setValue(null);
        dataPanaLaField.setValue(null);
        refresh();
    }

    @FXML
    private void addFilter() {
        filtreFacturi.setSeria(textValue(seriaField));
        filtreFacturi.setNumar(textValue(numarField));
        filtreFacturi.setClient(textValue(clientField));
        filtreFacturi.setDataDeLa(dataDeLaField.getValue());
        filtreFacturi.setDataPanaLa(dataPanaLaField.getValue());
        refresh();
    }

    private String textValue(TextField field) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            return null;
        }
        return value;
    }

}

