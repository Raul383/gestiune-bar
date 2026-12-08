package com.restaurant.controller;

import com.restaurant.App;
import com.restaurant.api.DashboardApi;
import com.restaurant.renderer.DashboardRenderer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DashboardController {

    // Titlu si data
    @FXML private Label titleLabel;
    @FXML private Label dataLabel;

    // Carduri statistici
    @FXML private Label vanzariLabel;
    @FXML private Label bonuriLabel;
    @FXML private Label bonMediuLabel;
    @FXML private Label comenziDeschiseLabel;

    // Tabele
    @FXML private TableView<?> produseVanduteTable;
    @FXML private TableView<?> stocuriTable;

    private final DashboardApi api = new DashboardApi();
    private final DashboardRenderer renderer = new DashboardRenderer();

    @FXML
    private void initialize() {
        renderer.render(api.loadContent(), titleLabel);
        DateTimeFormatter formatData = DateTimeFormatter.ofPattern(
                "EEEE, d MMMM yyyy", Locale.forLanguageTag("ro-RO"));
        dataLabel.setText(LocalDate.now().format(formatData));
    }

    // Incarcarea datelor
    @FXML
    private void refresh() {
        // de implementat: incarcarea statisticilor, produselor vandute si stocurilor.
    }

    // Navigare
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
}
