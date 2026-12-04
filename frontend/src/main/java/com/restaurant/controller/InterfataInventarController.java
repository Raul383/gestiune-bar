package com.restaurant.controller;

import com.restaurant.App;
import com.restaurant.api.InventarApi;
import com.restaurant.model.inventar.InventarItem;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class InterfataInventarController {

    @FXML private TextField denumireField;
    @FXML private CheckBox stocCriticCheck;
    @FXML private TableView<InventarItem> inventarTable;
    @FXML private Button btnRefresh;
    @FXML private Button btnCauta;
    @FXML private Button btnReset;
    @FXML private Label statusLabel;
    @FXML private Label valoareTotalaLabel;

    private InventarApi inventarApi;

    @FXML
    public void initialize() {
        // Evidențiem vizual rândurile cu stoc critic (cantitate <= stocMinim)
        inventarTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(InventarItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("");
                } else if (item.esteStocCritic()) {
                    setStyle("-fx-background-color: #fee4e2;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    public void initializeaza(InventarApi inventarApi) {
        this.inventarApi = inventarApi;
        refresh();
    }

    @FXML
    private void refresh() {
        if (inventarApi == null) return;

        seteazaIncarcare(true);
        statusLabel.setText("Se încarcă inventarul...");

        String denumire = denumireField.getText();
        boolean doarCritic = stocCriticCheck.isSelected();

        inventarApi.getInventar(denumire, doarCritic).whenComplete((lista, eroare) -> {
            Platform.runLater(() -> primesteInventar(lista, eroare));
        });
    }

    private void primesteInventar(List<InventarItem> lista, Throwable eroare) {
        seteazaIncarcare(false);

        if (eroare != null) {
            statusLabel.setText("Eroare la încărcarea inventarului. Verifică serverul backend.");
            return;
        }
        if (lista == null) {
            statusLabel.setText("Serverul nu a returnat date.");
            return;
        }

        inventarTable.getItems().setAll(lista);

        long critice = lista.stream().filter(InventarItem::esteStocCritic).count();
        BigDecimal totalValoare = lista.stream()
                .map(InventarItem::getValoareTotala)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        statusLabel.setText("Produse afișate: " + lista.size() + (critice > 0 ? " (⚠ " + critice + " sub stoc minim)" : ""));
        valoareTotalaLabel.setText("Valoare totală stoc afișat: " + totalValoare + " lei");
    }

    private void seteazaIncarcare(boolean seIncarca) {
        btnRefresh.setDisable(seIncarca);
        btnCauta.setDisable(seIncarca);
        btnReset.setDisable(seIncarca);
    }

    @FXML
    private void aplicaFiltre() {
        refresh();
    }

    @FXML
    private void reseteazaFiltre() {
        denumireField.clear();
        stocCriticCheck.setSelected(false);
        refresh();
    }

    @FXML
    private void backToDashboard() throws IOException {
        App.setRoot("Dashboard");
    }
}