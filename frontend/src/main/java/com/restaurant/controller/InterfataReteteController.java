package com.restaurant.controller;

import com.restaurant.App;
import com.restaurant.api.InventarApi;
import com.restaurant.api.MeniuApi;
import com.restaurant.api.ReteteApi;
import com.restaurant.model.inventar.InventarItem;
import com.restaurant.model.meniu.MeniuItem;
import com.restaurant.model.retete.RetetaItem;
import com.restaurant.model.retete.RetetaRequest;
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
import java.util.*;

public class InterfataReteteController {

    @FXML private TextField cautareProdusField;
    @FXML private ListView<MeniuItem> produseListView;
    @FXML private Label produsSelectatLabel;
    @FXML private Label statusLabel;
    @FXML private Button btnRefresh;
    @FXML private Button btnAdauga;
    @FXML private Button btnEditeaza;
    @FXML private Button btnSterge;
    @FXML private TableView<RetetaItem> retetaTable;
    @FXML private TableColumn<RetetaItem, BigDecimal> cantitateColumn;

    private ReteteApi reteteApi;
    private MeniuApi meniuApi;
    private InventarApi inventarApi;

    private final ObservableList<MeniuItem> produse = FXCollections.observableArrayList();
    private final FilteredList<MeniuItem> produseFiltrate = new FilteredList<>(produse, p -> true);
    private final ObservableList<InventarItem> inventar = FXCollections.observableArrayList();

    private MeniuItem produsCurent;

    @FXML
    private void initialize() {
        produseListView.setItems(produseFiltrate);
        produseListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(MeniuItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getDenumire());
            }
        });

        cautareProdusField.textProperty().addListener((obs, vechi, nou) -> {
            String termen = nou == null ? "" : nou.trim().toLowerCase(Locale.ROOT);
            produseFiltrate.setPredicate(item ->
                    termen.isEmpty() || (item.getDenumire() != null
                            && item.getDenumire().toLowerCase(Locale.ROOT).contains(termen)));
        });

        produseListView.getSelectionModel().selectedItemProperty().addListener((obs, vechi, nou) -> {
            produsCurent = nou;
            actualizeazaStareButoane();
            if (nou == null) {
                produsSelectatLabel.setText("Selectează un produs");
                retetaTable.getItems().clear();
                return;
            }
            produsSelectatLabel.setText("Rețetă: " + nou.getDenumire());
            incarcaReteta(nou.getId());
        });

        retetaTable.getSelectionModel().selectedItemProperty().addListener((obs, vechi, nou) ->
                actualizeazaStareButoane());

        configureazaColoanaZecimala(cantitateColumn);
    }

    public void initializeaza(ReteteApi reteteApi, MeniuApi meniuApi, InventarApi inventarApi) {
        this.reteteApi = reteteApi;
        this.meniuApi = meniuApi;
        this.inventarApi = inventarApi;
        refresh();
    }

    @FXML
    private void refresh() {
        if (meniuApi == null || inventarApi == null || reteteApi == null) {
            return;
        }

        btnRefresh.setDisable(true);
        afiseazaStatus("Se încarcă datele...");

        Long idSelectat = produsCurent != null ? produsCurent.getId() : null;

        meniuApi.loadMeniu().whenComplete((listaMeniu, eroareMeniu) -> Platform.runLater(() -> {
            if (eroareMeniu != null || listaMeniu == null) {
                btnRefresh.setDisable(false);
                afiseazaStatus("Produsele din meniu nu au putut fi încărcate.");
                return;
            }
            produse.setAll(listaMeniu);

            if (idSelectat != null) {
                produse.stream()
                        .filter(p -> Objects.equals(p.getId(), idSelectat))
                        .findFirst()
                        .ifPresent(p -> produseListView.getSelectionModel().select(p));
            }
        }));

        inventarApi.getInventar(null, false).whenComplete((listaInventar, eroareInventar) -> Platform.runLater(() -> {
            btnRefresh.setDisable(false);
            if (eroareInventar != null || listaInventar == null) {
                afiseazaStatus("Inventarul nu a putut fi încărcat.");
                return;
            }
            inventar.setAll(listaInventar);
            if (produsCurent != null) {
                incarcaReteta(produsCurent.getId());
            } else {
                afiseazaStatus("");
            }
        }));
    }

    private void incarcaReteta(Long meniuId) {
        afiseazaStatus("Se încarcă rețeta...");
        reteteApi.getRetete(meniuId).whenComplete((lista, eroare) -> Platform.runLater(() -> {
            if (eroare != null || lista == null) {
                afiseazaStatus("Rețeta nu a putut fi încărcată.");
                retetaTable.getItems().clear();
                return;
            }
            retetaTable.getItems().setAll(lista);
            afiseazaStatus("");
        }));
    }

    @FXML
    private void adaugaIngredient() {
        if (produsCurent == null) {
            return;
        }
        Optional<RetetaRequest> rezultat = arataDialogIngredient(null);
        rezultat.ifPresent(request -> {
            afiseazaStatus("Se salvează...");
            reteteApi.adaugaIngredient(request).whenComplete((salvat, eroare) -> Platform.runLater(() -> {
                if (eroare != null) {
                    afiseazaEroare("Nu s-a putut adăuga ingredientul", extrageMesaj(eroare));
                    afiseazaStatus("");
                    return;
                }
                incarcaReteta(produsCurent.getId());
            }));
        });
    }

    @FXML
    private void editeazaIngredient() {
        RetetaItem selectat = retetaTable.getSelectionModel().getSelectedItem();
        if (produsCurent == null || selectat == null) {
            return;
        }
        Optional<RetetaRequest> rezultat = arataDialogIngredient(selectat);
        rezultat.ifPresent(request -> {
            afiseazaStatus("Se actualizează...");
            reteteApi.modificaIngredient(selectat.getId(), request).whenComplete((salvat, eroare) -> Platform.runLater(() -> {
                if (eroare != null) {
                    afiseazaEroare("Nu s-a putut modifica ingredientul", extrageMesaj(eroare));
                    afiseazaStatus("");
                    return;
                }
                incarcaReteta(produsCurent.getId());
            }));
        });
    }

    @FXML
    private void stergeIngredient() {
        RetetaItem selectat = retetaTable.getSelectionModel().getSelectedItem();
        if (produsCurent == null || selectat == null) {
            return;
        }

        Alert confirmare = new Alert(Alert.AlertType.CONFIRMATION);
        stilizeazaDialog(confirmare);
        confirmare.setTitle("Ștergere ingredient");
        confirmare.setHeaderText("Ștergi „" + selectat.getInventarDenumire() + "” din rețetă?");
        confirmare.setContentText("Această acțiune nu șterge produsul din inventar.");

        confirmare.showAndWait().filter(r -> r == ButtonType.OK).ifPresent(r -> {
            afiseazaStatus("Se șterge...");
            reteteApi.stergeIngredient(selectat.getId()).whenComplete((v, eroare) -> Platform.runLater(() -> {
                if (eroare != null) {
                    afiseazaEroare("Nu s-a putut șterge ingredientul", extrageMesaj(eroare));
                    afiseazaStatus("");
                    return;
                }
                incarcaReteta(produsCurent.getId());
            }));
        });
    }

    private Optional<RetetaRequest> arataDialogIngredient(RetetaItem existent) {
        Dialog<RetetaRequest> dialog = new Dialog<>();
        stilizeazaDialog(dialog);
        dialog.setTitle(existent == null ? "Adaugă ingredient" : "Editează ingredient");
        dialog.setHeaderText("Produs: " + produsCurent.getDenumire());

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

        TextField cantitateField = new TextField();
        cantitateField.setPromptText("ex. 50");

        ComboBox<String> unitateBox = new ComboBox<>();
        unitateBox.setPrefWidth(140);

        TextField observatiiField = new TextField();
        observatiiField.setPromptText("opțional");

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
            if (existent.getCantitate() != null) {
                cantitateField.setText(existent.getCantitate().stripTrailingZeros().toPlainString());
            }
            if (existent.getUnitateMasura() != null) {
                unitateBox.setValue(existent.getUnitateMasura());
            }
            if (existent.getObservatii() != null) {
                observatiiField.setText(existent.getObservatii());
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
        grid.add(new Label("Cantitate:"), 0, 1);
        grid.add(cantitateField, 1, 1);
        grid.add(new Label("Unitate:"), 0, 2);
        grid.add(unitateBox, 1, 2);
        grid.add(new Label("Observații:"), 0, 3);
        grid.add(observatiiField, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != btnSalveaza) {
                return null;
            }
            InventarItem ales = ingredientBox.getValue();
            String unitate = unitateBox.getValue();
            String cantText = cantitateField.getText() == null ? "" : cantitateField.getText().trim().replace(',', '.');
            BigDecimal cantitate;
            try {
                cantitate = new BigDecimal(cantText);
            } catch (NumberFormatException ex) {
                afiseazaEroare("Date invalide", "Cantitatea trebuie să fie un număr pozitiv.");
                return null;
            }
            if (ales == null || unitate == null || unitate.isBlank() || cantitate.compareTo(BigDecimal.ZERO) <= 0) {
                afiseazaEroare("Date invalide", "Completează ingredientul, unitatea și o cantitate pozitivă.");
                return null;
            }
            String obs = observatiiField.getText() == null || observatiiField.getText().isBlank()
                    ? null
                    : observatiiField.getText().trim();
            return new RetetaRequest(produsCurent.getId(), ales.getId(), cantitate, unitate, obs);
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
        boolean areProdus = produsCurent != null;
        boolean areIngredientSelectat = retetaTable.getSelectionModel().getSelectedItem() != null;
        btnAdauga.setDisable(!areProdus);
        btnEditeaza.setDisable(!areProdus || !areIngredientSelectat);
        btnSterge.setDisable(!areProdus || !areIngredientSelectat);
    }

    private void configureazaColoanaZecimala(TableColumn<RetetaItem, BigDecimal> coloana) {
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
                getClass().getResource("/com/restaurant/style/retete.css").toExternalForm()
        );
        pane.getStyleClass().add("retete-dialog");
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
    private void goToFacturi() throws IOException {
        App.setRoot("InterfataFacturi");
    }

    @FXML
    private void goToRapoarte() throws IOException {
        App.setRoot("InterfataRapoarte");
    }

    @FXML
    private void goToRisipa() throws IOException {
    App.setRoot("InterfataRisipa");
    }
}