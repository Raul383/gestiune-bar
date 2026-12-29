package com.restaurant.controller;

import com.restaurant.App;
import com.restaurant.api.InventarApi;
import com.restaurant.api.RisipaApi;
import com.restaurant.model.inventar.InventarItem;
import com.restaurant.model.risipa.RisipaItem;
import com.restaurant.model.risipa.RisipaRequest;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class InterfataRisipaController {

    private static final DateTimeFormatter DATA_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML private DatePicker deLaPicker;
    @FXML private DatePicker panaLaPicker;
    @FXML private TextField cautareField;
    @FXML private Label statusLabel;
    @FXML private Button btnRefresh;
    @FXML private Button btnAdauga;
    @FXML private Button btnEditeaza;
    @FXML private Button btnSterge;
    @FXML private TableView<RisipaItem> risipaTable;
    @FXML private TableColumn<RisipaItem, LocalDate> dataColumn;
    @FXML private TableColumn<RisipaItem, BigDecimal> cantitateColumn;

    private RisipaApi risipaApi;
    private InventarApi inventarApi;

    private final ObservableList<RisipaItem> inregistrari = FXCollections.observableArrayList();
    private final FilteredList<RisipaItem> inregistrariFiltrate = new FilteredList<>(inregistrari, r -> true);
    private final ObservableList<InventarItem> inventar = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        risipaTable.setItems(inregistrariFiltrate);

        cautareField.textProperty().addListener((obs, vechi, nou) -> aplicaFiltruText());

        risipaTable.getSelectionModel().selectedItemProperty().addListener((obs, vechi, nou) ->
                actualizeazaStareButoane());

        dataColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate valoare, boolean gol) {
                super.updateItem(valoare, gol);
                setText(gol || valoare == null ? null : DATA_FORMAT.format(valoare));
            }
        });

        configureazaColoanaZecimala(cantitateColumn);
    }

    public void initializeaza(RisipaApi risipaApi, InventarApi inventarApi) {
        this.risipaApi = risipaApi;
        this.inventarApi = inventarApi;
        refresh();
    }

    @FXML
    private void refresh() {
        if (risipaApi == null || inventarApi == null) {
            return;
        }
        btnRefresh.setDisable(true);
        afiseazaStatus("Se încarcă datele...");

        inventarApi.getInventar(null, false).whenComplete((listaInventar, eroareInventar) -> Platform.runLater(() -> {
            if (eroareInventar == null && listaInventar != null) {
                inventar.setAll(listaInventar);
            }
            incarcaRisipa();
        }));
    }

    @FXML
    private void aplicaFiltre() {
        LocalDate deLa = deLaPicker.getValue();
        LocalDate panaLa = panaLaPicker.getValue();
        if (deLa != null && panaLa != null && deLa.isAfter(panaLa)) {
            afiseazaEroare("Filtru invalid", "Data de început nu poate fi după data de sfârșit.");
            return;
        }
        incarcaRisipa();
    }

    @FXML
    private void reseteazaFiltre() {
        deLaPicker.setValue(null);
        panaLaPicker.setValue(null);
        cautareField.clear();
        incarcaRisipa();
    }

    private void incarcaRisipa() {
        afiseazaStatus("Se încarcă înregistrările...");
        risipaApi.getRisipa(deLaPicker.getValue(), panaLaPicker.getValue())
                .whenComplete((lista, eroare) -> Platform.runLater(() -> {
                    btnRefresh.setDisable(false);
                    if (eroare != null || lista == null) {
                        afiseazaStatus("Datele de risipă nu au putut fi încărcate.");
                        inregistrari.clear();
                        return;
                    }
                    inregistrari.setAll(lista);
                    aplicaFiltruText();
                    afiseazaStatus("");
                }));
    }

    private void aplicaFiltruText() {
        String termen = cautareField.getText() == null ? "" : cautareField.getText().trim().toLowerCase(Locale.ROOT);
        inregistrariFiltrate.setPredicate(item -> {
            if (termen.isEmpty()) {
                return true;
            }
            boolean matchIngredient = item.getInventarDenumire() != null
                    && item.getInventarDenumire().toLowerCase(Locale.ROOT).contains(termen);
            boolean matchMotiv = item.getMotiv() != null
                    && item.getMotiv().toLowerCase(Locale.ROOT).contains(termen);
            return matchIngredient || matchMotiv;
        });
    }

    @FXML
    private void adaugaRisipa() {
        Optional<RisipaRequest> rezultat = arataDialogRisipa(null);
        rezultat.ifPresent(request -> {
            afiseazaStatus("Se salvează...");
            risipaApi.adauga(request).whenComplete((salvat, eroare) -> Platform.runLater(() -> {
                if (eroare != null) {
                    afiseazaEroare("Nu s-a putut adăuga risipa", extrageMesaj(eroare));
                    afiseazaStatus("");
                    return;
                }
                refresh();
            }));
        });
    }

    @FXML
    private void editeazaRisipa() {
        RisipaItem selectat = risipaTable.getSelectionModel().getSelectedItem();
        if (selectat == null) {
            return;
        }
        Optional<RisipaRequest> rezultat = arataDialogRisipa(selectat);
        rezultat.ifPresent(request -> {
            afiseazaStatus("Se actualizează...");
            risipaApi.modifica(selectat.getId(), request).whenComplete((salvat, eroare) -> Platform.runLater(() -> {
                if (eroare != null) {
                    afiseazaEroare("Nu s-a putut modifica risipa", extrageMesaj(eroare));
                    afiseazaStatus("");
                    return;
                }
                refresh();
            }));
        });
    }

    @FXML
    private void stergeRisipa() {
        RisipaItem selectat = risipaTable.getSelectionModel().getSelectedItem();
        if (selectat == null) {
            return;
        }

        Alert confirmare = new Alert(Alert.AlertType.CONFIRMATION);
        stilizeazaDialog(confirmare);
        confirmare.setTitle("Ștergere risipă");
        confirmare.setHeaderText("Ștergi risipa pentru „" + selectat.getInventarDenumire() + "”?");
        confirmare.setContentText("Cantitatea va fi readăugată automat în inventar.");

        confirmare.showAndWait().filter(r -> r == ButtonType.OK).ifPresent(r -> {
            afiseazaStatus("Se șterge...");
            risipaApi.sterge(selectat.getId()).whenComplete((v, eroare) -> Platform.runLater(() -> {
                if (eroare != null) {
                    afiseazaEroare("Nu s-a putut șterge înregistrarea", extrageMesaj(eroare));
                    afiseazaStatus("");
                    return;
                }
                refresh();
            }));
        });
    }

    private Optional<RisipaRequest> arataDialogRisipa(RisipaItem existent) {
        Dialog<RisipaRequest> dialog = new Dialog<>();
        stilizeazaDialog(dialog);
        dialog.setTitle(existent == null ? "Adaugă risipă" : "Editează risipă");
        dialog.setHeaderText(existent == null ? "Înregistrează o pierdere din stoc" : "Modifică înregistrarea de risipă");

        ButtonType btnSalveaza = new ButtonType("Salvează", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalveaza, ButtonType.CANCEL);

        ComboBox<InventarItem> ingredientBox = new ComboBox<>(inventar);
        ingredientBox.setPrefWidth(260);
        ingredientBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(InventarItem item) {
                if (item == null) return "";
                return item.getDenumire() + " (" + item.getUnitateMasura() + ")";
            }

            @Override
            public InventarItem fromString(String s) {
                return null;
            }
        });

        DatePicker dataPicker = new DatePicker(LocalDate.now());
        dataPicker.setPrefWidth(180);

        TextField cantitateField = new TextField();
        cantitateField.setPromptText("ex. 0.5");

        ComboBox<String> unitateBox = new ComboBox<>();
        unitateBox.setPrefWidth(140);

        TextField motivField = new TextField();
        motivField.setPromptText("ex. expirat, spart, vărsat");

        ingredientBox.valueProperty().addListener((obs, vechi, nou) -> {
            if (nou == null) {
                unitateBox.getItems().clear();
                return;
            }
            List<String> compatibile = unitatiCompatibile(nou.getUnitateMasura());
            unitateBox.getItems().setAll(compatibile);
            if (!compatibile.isEmpty()) {
                unitateBox.setValue(compatibile.get(0));
            }
        });

        if (existent != null) {
            inventar.stream()
                    .filter(i -> Objects.equals(i.getId(), existent.getInventarId()))
                    .findFirst()
                    .ifPresent(ingredientBox::setValue);
            if (existent.getDataRisipa() != null) {
                dataPicker.setValue(existent.getDataRisipa());
            }
            if (existent.getCantitate() != null) {
                cantitateField.setText(existent.getCantitate().stripTrailingZeros().toPlainString());
            }
            if (existent.getUnitateMasura() != null) {
                unitateBox.setValue(existent.getUnitateMasura());
            }
            if (existent.getMotiv() != null) {
                motivField.setText(existent.getMotiv());
            }
        } else if (!inventar.isEmpty()) {
            ingredientBox.getSelectionModel().selectFirst();
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Ingredient:"), 0, 0);
        grid.add(ingredientBox, 1, 0);
        grid.add(new Label("Data:"), 0, 1);
        grid.add(dataPicker, 1, 1);
        grid.add(new Label("Cantitate:"), 0, 2);
        grid.add(cantitateField, 1, 2);
        grid.add(new Label("Unitate:"), 0, 3);
        grid.add(unitateBox, 1, 3);
        grid.add(new Label("Motiv:"), 0, 4);
        grid.add(motivField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != btnSalveaza) {
                return null;
            }
            InventarItem ales = ingredientBox.getValue();
            LocalDate data = dataPicker.getValue();
            String unitate = unitateBox.getValue();
            String cantText = cantitateField.getText() == null ? "" : cantitateField.getText().trim().replace(',', '.');
            BigDecimal cantitate;
            try {
                cantitate = new BigDecimal(cantText);
            } catch (NumberFormatException ex) {
                afiseazaEroare("Date invalide", "Cantitatea trebuie să fie un număr pozitiv.");
                return null;
            }
            if (ales == null || data == null || unitate == null || unitate.isBlank()
                    || cantitate.compareTo(BigDecimal.ZERO) <= 0) {
                afiseazaEroare("Date invalide", "Completează ingredientul, data, unitatea și o cantitate pozitivă.");
                return null;
            }
            String motiv = motivField.getText() == null || motivField.getText().isBlank()
                    ? null
                    : motivField.getText().trim();
            return new RisipaRequest(ales.getId(), data, cantitate, unitate, motiv);
        });

        return dialog.showAndWait();
    }

    private List<String> unitatiCompatibile(String unitateInventar) {
        if (unitateInventar == null || unitateInventar.isBlank()) {
            return List.of("buc", "g", "kg", "ml", "cl", "l");
        }
        String u = unitateInventar.trim().toLowerCase(Locale.ROOT);
        if (u.equals("g") || u.equals("kg")) {
            return List.of("g", "kg");
        }
        if (u.equals("ml") || u.equals("cl") || u.equals("l")) {
            return List.of("ml", "cl", "l");
        }
        return List.of(unitateInventar.trim());
    }

    private void actualizeazaStareButoane() {
        boolean selectat = risipaTable.getSelectionModel().getSelectedItem() != null;
        btnEditeaza.setDisable(!selectat);
        btnSterge.setDisable(!selectat);
    }

    private void configureazaColoanaZecimala(TableColumn<RisipaItem, BigDecimal> coloana) {
        coloana.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal valoare, boolean gol) {
                super.updateItem(valoare, gol);
                if (gol || valoare == null) {
                    setText(null);
                    return;
                }
                BigDecimal numar = valoare.stripTrailingZeros();
                NumberFormat format = NumberFormat.getNumberInstance(Locale.forLanguageTag("ro-RO"));
                format.setMinimumFractionDigits(0);
                format.setMaximumFractionDigits(Math.max(0, numar.scale()));
                setText(format.format(numar));
            }
        });
    }

    private void stilizeazaDialog(Dialog<?> dialog) {
        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().add(
                getClass().getResource("/com/restaurant/style/risipa.css").toExternalForm()
        );
        pane.getStyleClass().add("risipa-dialog");
    }

    private void afiseazaStatus(String mesaj) {
        statusLabel.setText(mesaj);
        boolean vizibil = !mesaj.isBlank();
        statusLabel.setVisible(vizibil);
        statusLabel.setManaged(vizibil);
    }

    private void afiseazaEroare(String titlu, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        stilizeazaDialog(alert);
        alert.setTitle("Eroare");
        alert.setHeaderText(titlu);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

    private String extrageMesaj(Throwable eroare) {
        Throwable cauza = eroare.getCause() != null ? eroare.getCause() : eroare;
        return cauza.getMessage() != null && !cauza.getMessage().isBlank()
                ? cauza.getMessage()
                : "A apărut o eroare la comunicarea cu serverul.";
    }

    // Navigare
    @FXML
    private void goToDashboard() throws IOException {
        App.setRoot("Dashboard");
    }

    @FXML
    private void goToMese() throws IOException {
        App.setRoot("interfataMese");
    }

    @FXML
    private void goToMeniu() throws IOException {
        App.setRoot("Meniu");
    }

    @FXML
    private void goToInventar() throws IOException {
        App.setRoot("InterfataInventar");
    }

    @FXML
    private void goToRetete() throws IOException {
        App.setRoot("InterfataRetete");
    }

    @FXML
    private void goToFacturi() throws IOException {
        App.setRoot("InterfataFacturi");
    }

    @FXML
    private void goToRapoarte() throws IOException {
        App.setRoot("InterfataRapoarte");
    }
}