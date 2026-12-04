package com.restaurant.controller;

import com.restaurant.App;
import com.restaurant.api.FacturiApi;
import com.restaurant.model.facturi.Factura;
import com.restaurant.model.facturi.FiltreFacturi;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class InterfataFacturiController {

    // Panouri și navigare.
    @FXML private VBox listaPane;
    @FXML private BorderPane detaliiPane;
    @FXML private Button btnInapoi;
    @FXML private ScrollPane bonScrollPane;

    // Lista de bonuri.
    @FXML private TableView<Factura> facturiTable;
    @FXML private Button btnRefresh;
    @FXML private Label statusLabel;

    // Câmpuri și butoane pentru filtre.
    @FXML private TextField seriaField;
    @FXML private TextField numarField;
    @FXML private DatePicker dataDeLaField;
    @FXML private DatePicker dataPanaLaField;
    @FXML private Button btnAddFilter;
    @FXML private Button btnClearFilter;

    // Datele afișate pe bon.
    @FXML private Label facturaTitluLabel;
    @FXML private Label dataEmiteriiLabel;
    @FXML private Label metodaPlataLabel;
    @FXML private Label comandaLabel;
    @FXML private Label vanzatorDenumireLabel;
    @FXML private Label vanzatorCuiLabel;
    @FXML private Label vanzatorAdresaLabel;
    @FXML private Label totalFaraTvaLabel;
    @FXML private Label totalTvaLabel;
    @FXML private Label totalPlataLabel;

    // API, date locale și formatare.
    private FacturiApi facturiApi;
    private List<Factura> listaFacturi = new ArrayList<>();
    private final FiltreFacturi filtreFacturi = new FiltreFacturi();
    private final DateTimeFormatter formatData = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Inițializare.
    @FXML
    private void initialize() {
        facturiTable.setRowFactory(this::creeazaRand);
    }

    public void initializeaza(FacturiApi facturiApi) {
        this.facturiApi = facturiApi;
        refresh();
    }

    private TableRow<Factura> creeazaRand(TableView<Factura> tabel) {
        TableRow<Factura> rand = new TableRow<>();
        rand.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2 && !rand.isEmpty()) {
                deschideBon(rand.getItem());
            }
        });
        return rand;
    }

    // Încărcarea bonurilor.
    @FXML
    private void refresh() {
        seteazaIncarcare(true);
        statusLabel.setText("Se încarcă bonurile…");

        CompletableFuture<List<Factura>> cerere = facturiApi.getFacturi(filtreFacturi);
        cerere.whenComplete((lista, eroare) -> {
            Platform.runLater(() -> {
                primesteFacturi(lista, eroare);
            });
        });
    }

    private void primesteFacturi(List<Factura> lista, Throwable eroare) {
        seteazaIncarcare(false);
        if (eroare != null) {
            statusLabel.setText("Bonurile nu au putut fi încărcate.");
            return;
        }

        listaFacturi = lista;
        facturiTable.getItems().setAll(listaFacturi);
        statusLabel.setText("Bonuri afișate: " + listaFacturi.size());
    }

    private void seteazaIncarcare(boolean seIncarca) {
        btnRefresh.setDisable(seIncarca);
        btnAddFilter.setDisable(seIncarca);
        btnClearFilter.setDisable(seIncarca);
    }

    // Aplicarea și ștergerea filtrelor.
    @FXML
    private void aplicaFiltre() {
        filtreFacturi.setSeria(textFiltru(seriaField));
        filtreFacturi.setNumar(textFiltru(numarField));
        filtreFacturi.setDataDeLa(dataDeLaField.getValue());
        filtreFacturi.setDataPanaLa(dataPanaLaField.getValue());
        refresh();
    }

    @FXML
    private void stergeFiltre() {
        filtreFacturi.clear();
        seriaField.clear();
        numarField.clear();
        dataDeLaField.setValue(null);
        dataPanaLaField.setValue(null);
        refresh();
    }

    private String textFiltru(TextField camp) {
        String valoare = camp.getText().trim();
        if (valoare.isEmpty()) {
            return null;
        }
        return valoare;
    }

    // Navigarea între listă, bon și dashboard.
    @FXML
    private void inapoi() throws IOException {
        if (detaliiPane.isVisible()) {
            afiseazaLista();
        } else {
            App.setRoot("Dashboard");
        }
    }

    private void deschideBon(Factura factura) {
        completeazaBon(factura);
        seteazaVizibilitate(listaPane, false);
        seteazaVizibilitate(detaliiPane, true);
        btnInapoi.setText("← Înapoi la bonuri");
        bonScrollPane.setVvalue(0);
        btnInapoi.requestFocus();
    }

    private void afiseazaLista() {
        seteazaVizibilitate(detaliiPane, false);
        seteazaVizibilitate(listaPane, true);
        btnInapoi.setText("← Înapoi la dashboard");
        facturiTable.requestFocus();
    }

    private void seteazaVizibilitate(Node panou, boolean vizibil) {
        panou.setVisible(vizibil);
        panou.setManaged(vizibil);
    }

    // Completarea datelor bonului selectat.
    private void completeazaBon(Factura factura) {
        facturaTitluLabel.setText("Bon " + textDetaliu(factura.getSeria())
                + "-" + textDetaliu(factura.getNumar()));
        dataEmiteriiLabel.setText(dataDetaliu(factura.getDataEmiterii()));
        metodaPlataLabel.setText(textDetaliu(factura.getMetodaPlata()));

        comandaLabel.setText("—");
        if (factura.getComandaId() != null) {
            comandaLabel.setText(factura.getComandaId().toString());
        }

        vanzatorDenumireLabel.setText(textDetaliu(factura.getVanzatorDenumire()));
        vanzatorCuiLabel.setText(textDetaliu(factura.getVanzatorCui()));
        vanzatorAdresaLabel.setText(textDetaliu(factura.getVanzatorAdresa()));
        totalFaraTvaLabel.setText(sumaDetaliu(factura.getTotalFaraTva()));
        totalTvaLabel.setText(sumaDetaliu(factura.getTotalTva()));
        totalPlataLabel.setText(sumaDetaliu(factura.getTotalPlata()));

        // de implementat: adăugarea produselor în produseBonBox din liniile bonului.
    }

    // Formatarea valorilor pentru afișare.
    private String textDetaliu(String valoare) {
        if (valoare == null || valoare.isBlank()) {
            return "—";
        }
        return valoare;
    }

    private String dataDetaliu(LocalDateTime valoare) {
        if (valoare == null) {
            return "—";
        }
        return formatData.format(valoare);
    }

    private String sumaDetaliu(BigDecimal valoare) {
        if (valoare == null) {
            return "—";
        }
        NumberFormat formatSuma = NumberFormat.getNumberInstance(Locale.forLanguageTag("ro-RO"));
        formatSuma.setMinimumFractionDigits(2);
        formatSuma.setMaximumFractionDigits(2);
        return formatSuma.format(valoare);
    }
}

