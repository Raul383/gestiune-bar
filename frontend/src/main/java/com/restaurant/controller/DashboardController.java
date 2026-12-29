package com.restaurant.controller;

import com.restaurant.App;
import com.restaurant.api.DashboardApi;
import com.restaurant.model.dashboard.DateDashboard;
import com.restaurant.model.dashboard.ProdusVandut;
import com.restaurant.model.inventar.InventarItem;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class DashboardController {

    // Data si actualizare
    @FXML private Label dataLabel;
    @FXML private Button btnRefresh;
    @FXML private Label statusLabel;

    // Carduri statistici
    @FXML private Label vanzariLabel;
    @FXML private Label bonuriLabel;
    @FXML private Label bonMediuLabel;
    @FXML private Label comenziDeschiseLabel;

    // Tabele
    @FXML private TableView<ProdusVandut> produseVanduteTable;
    @FXML private TableView<InventarItem> stocuriTable;

    // Coloane numerice
    @FXML private TableColumn<ProdusVandut, BigDecimal> cantitateProdusColumn;
    @FXML private TableColumn<ProdusVandut, BigDecimal> valoareProdusColumn;
    @FXML private TableColumn<InventarItem, BigDecimal> stocColumn;
    @FXML private TableColumn<InventarItem, BigDecimal> stocMinimColumn;

    // Dependinte
    private DashboardApi dashboardApi;

    // Initializare
    @FXML
    private void initialize() {
        actualizeazaData();
        configureazaColoanaZecimala(cantitateProdusColumn);
        configureazaColoanaZecimala(valoareProdusColumn);
        configureazaColoanaZecimala(stocColumn);
        configureazaColoanaZecimala(stocMinimColumn);
    }

    public void initializeaza(DashboardApi dashboardApi) {
        this.dashboardApi = dashboardApi;
        refresh();
    }

    private void actualizeazaData() {
        DateTimeFormatter formatData = DateTimeFormatter.ofPattern(
                "EEEE, d MMMM yyyy", Locale.forLanguageTag("ro-RO"));
        dataLabel.setText(LocalDate.now().format(formatData));
    }

    // Incarcarea datelor
    @FXML
    private void refresh() {
        if (dashboardApi == null) {
            return;
        }

        actualizeazaData();
        btnRefresh.setDisable(true);
        afiseazaStatus("Se încarcă datele...");

        CompletableFuture<DateDashboard> cerere = dashboardApi.getDashboard();
        cerere.whenComplete((date, eroare) -> {
            Platform.runLater(() -> {
                primesteDashboard(date, eroare);
            });
        });
    }

    private void primesteDashboard(DateDashboard date, Throwable eroare) {
        btnRefresh.setDisable(false);
        if (eroare != null || date == null) {
            afiseazaStatus("Datele dashboardului nu au putut fi actualizate.");
            return;
        }

        afiseazaDashboard(date);
        afiseazaStatus("");
    }

    // Afisare si formatare
    private void afiseazaDashboard(DateDashboard date) {
        vanzariLabel.setText(formateazaZecimal(date.getTotalVanzari()));
        bonuriLabel.setText(formateazaNumar(date.getNumarBonuri()));
        bonMediuLabel.setText(formateazaZecimal(date.getBonMediu()));
        comenziDeschiseLabel.setText(formateazaNumar(date.getComenziDeschise()));

        if (date.getProduseVandute() == null) {
            produseVanduteTable.getItems().clear();
        } else {
            produseVanduteTable.getItems().setAll(date.getProduseVandute());
        }

        if (date.getStocuriDeCompletat() == null) {
            stocuriTable.getItems().clear();
        } else {
            stocuriTable.getItems().setAll(date.getStocuriDeCompletat());
        }
    }

    private <T> void configureazaColoanaZecimala(TableColumn<T, BigDecimal> coloana) {
        coloana.setCellFactory(coloanaTabel -> new TableCell<T, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal valoare, boolean gol) {
                super.updateItem(valoare, gol);
                if (gol || valoare == null) {
                    setText(null);
                    return;
                }
                setText(formateazaZecimal(valoare));
            }
        });
    }

    private String formateazaZecimal(BigDecimal valoare) {
        if (valoare == null) {
            return "—";
        }

        BigDecimal numar = valoare.stripTrailingZeros();
        NumberFormat format = NumberFormat.getNumberInstance(Locale.forLanguageTag("ro-RO"));
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(Math.max(0, numar.scale()));
        return format.format(numar);
    }

    private String formateazaNumar(Long valoare) {
        if (valoare == null) {
            return "—";
        }
        return valoare.toString();
    }

    private void afiseazaStatus(String mesaj) {
        statusLabel.setText(mesaj);
        boolean vizibil = !mesaj.isBlank();
        statusLabel.setVisible(vizibil);
        statusLabel.setManaged(vizibil);
    }

    // Navigare
    @FXML
    private void goToRapoarte() throws IOException {
        App.setRoot("InterfataRapoarte");
    }

    @FXML
    private void goToMese() throws IOException {
        App.setRoot("interfataMese");
    }

    @FXML
    private void goToFacturi() throws IOException {
        App.setRoot("InterfataFacturi");
    }

    @FXML
    private void goToInventar() throws IOException {
        App.setRoot("InterfataInventar");
    }

    @FXML
    private void goToMeniu() throws IOException {
        App.setRoot("Meniu");
    }
    
    @FXML
    private void goToRetete() throws IOException {
        App.setRoot("InterfataRetete");
    }

    @FXML
    private void goToRisipa() throws IOException {
    App.setRoot("InterfataRisipa");
    }
}

