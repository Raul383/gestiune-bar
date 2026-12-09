package com.restaurant.controller;

import com.restaurant.App;
import com.restaurant.api.InventarApi;
import com.restaurant.model.inventar.InventarItem;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

public class InterfataInventarController {

    @FXML private TextField denumireField;
    @FXML private CheckBox stocCriticCheck;
    @FXML private TableView<InventarItem> inventarTable;
    @FXML private Button btnAdauga;
    @FXML private Button btnRefresh;
    @FXML private Button btnCauta;
    @FXML private Button btnReset;
    @FXML private Button btnAprovizioneaza;
    @FXML private Button btnEditeaza;
    @FXML private Button btnSterge;
    @FXML private Label statusLabel;
    @FXML private Label valoareTotalaLabel;

    private InventarApi inventarApi;

    @FXML
    public void initialize() {
        inventarTable.setRowFactory(tv -> {
            TableRow<InventarItem> row = new TableRow<>() {
                @Override
                protected void updateItem(InventarItem item, boolean empty) {
                    super.updateItem(item, empty);
                    getStyleClass().remove("stoc-critic");
                    if (!empty && item != null && item.esteStocCritic()) {
                        getStyleClass().add("stoc-critic");
                    }
                }
            };
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    deschideEditare();
                }
            });
            return row;
        });

        inventarTable.getSelectionModel().selectedItemProperty().addListener((obs, vechi, nou) -> {
            boolean faraSelectie = (nou == null);
            btnAprovizioneaza.setDisable(faraSelectie);
            btnEditeaza.setDisable(faraSelectie);
            btnSterge.setDisable(faraSelectie);
        });

        denumireField.setOnAction(e -> aplicaFiltre());
        stocCriticCheck.setOnAction(e -> aplicaFiltre());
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

        inventarApi.getInventar(denumire, doarCritic).whenComplete((lista, eroare) ->
                Platform.runLater(() -> primesteInventar(lista, eroare))
        );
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

    @FXML
    private void deschideAdaugare() {
        Optional<InventarItem> rezultat = arataDialogProdus("Adaugă produs în inventar", null);
        rezultat.ifPresent(nou -> {
            seteazaIncarcare(true);
            inventarApi.adaugaProdus(nou).whenComplete((salvat, eroare) ->
                    Platform.runLater(() -> {
                        if (eroare != null) {
                            seteazaIncarcare(false);
                            arataEroare("Nu s-a putut adăuga produsul", extrageMesajEroare(eroare));
                        } else {
                            refresh();
                        }
                    })
            );
        });
    }

    @FXML
    private void deschideEditare() {
        InventarItem selectat = inventarTable.getSelectionModel().getSelectedItem();
        if (selectat == null) return;

        Optional<InventarItem> rezultat = arataDialogProdus("Editează produs: " + selectat.getDenumire(), selectat);
        rezultat.ifPresent(modificat -> {
            seteazaIncarcare(true);
            inventarApi.modificaProdus(selectat.getId(), modificat).whenComplete((salvat, eroare) ->
                    Platform.runLater(() -> {
                        if (eroare != null) {
                            seteazaIncarcare(false);
                            arataEroare("Nu s-a putut modifica produsul", extrageMesajEroare(eroare));
                        } else {
                            refresh();
                        }
                    })
            );
        });
    }

    @FXML
    private void deschideAprovizionare() {
        InventarItem selectat = inventarTable.getSelectionModel().getSelectedItem();
        if (selectat == null) return;

        Dialog<Pair<BigDecimal, BigDecimal>> dialog = new Dialog<>();
        dialog.setTitle("Aprovizionare stoc");
        dialog.setHeaderText("Adaugă în stoc pentru: " + selectat.getDenumire()
                + " (stoc curent: " + selectat.getCantitate() + " " + selectat.getUnitateMasura() + ")");
        stilizeazaDialog(dialog);

        ButtonType btnSalveaza = new ButtonType("Aprovizionează", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalveaza, ButtonType.CANCEL);

        GridPane grid = creeazaGridFormular();
        TextField cantitateInput = new TextField();
        cantitateInput.setPromptText("ex: 10 sau 2.5");
        TextField pretInput = new TextField(
                selectat.getPretAchizitie() != null ? selectat.getPretAchizitie().toPlainString() : ""
        );
        pretInput.setPromptText("opțional (lei)");

        grid.add(new Label("Cantitate adăugată (" + selectat.getUnitateMasura() + "):"), 0, 0);
        grid.add(cantitateInput, 1, 0);
        grid.add(new Label("Preț achiziție nou (lei):"), 0, 1);
        grid.add(pretInput, 1, 1);

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(cantitateInput::requestFocus);

        dialog.setResultConverter(btn -> {
            if (btn != btnSalveaza) return null;
            BigDecimal cant = parseazaDecimal(cantitateInput.getText(), "Cantitatea adăugată");
            if (cant == null || cant.compareTo(BigDecimal.ZERO) <= 0) {
                arataEroare("Date invalide", "Cantitatea adăugată trebuie să fie mai mare decât 0.");
                return null;
            }
            BigDecimal pret = null;
            if (!pretInput.getText().isBlank()) {
                pret = parseazaDecimal(pretInput.getText(), "Prețul de achiziție");
                if (pret == null || pret.compareTo(BigDecimal.ZERO) < 0) {
                    arataEroare("Date invalide", "Prețul de achiziție nu poate fi negativ.");
                    return null;
                }
            }
            return new Pair<>(cant, pret);
        });

        dialog.showAndWait().ifPresent(date -> {
            seteazaIncarcare(true);
            inventarApi.aprovizioneaza(selectat.getId(), date.getKey(), date.getValue()).whenComplete((rez, eroare) ->
                    Platform.runLater(() -> {
                        if (eroare != null) {
                            seteazaIncarcare(false);
                            arataEroare("Eroare la aprovizionare", extrageMesajEroare(eroare));
                        } else {
                            refresh();
                        }
                    })
            );
        });
    }

    @FXML
    private void stergeSelectat() {
        InventarItem selectat = inventarTable.getSelectionModel().getSelectedItem();
        if (selectat == null) return;

        Alert confirmare = new Alert(Alert.AlertType.CONFIRMATION);
        confirmare.setTitle("Confirmare ștergere");
        confirmare.setHeaderText("Ștergi produsul „" + selectat.getDenumire() + "” din inventar?");
        confirmare.setContentText("Acțiunea va elimina produsul din lista activă de stocuri.");
        stilizeazaDialog(confirmare);

        Optional<ButtonType> raspuns = confirmare.showAndWait();
        if (raspuns.isPresent() && raspuns.get() == ButtonType.OK) {
            seteazaIncarcare(true);
            inventarApi.stergeProdus(selectat.getId()).whenComplete((v, eroare) ->
                    Platform.runLater(() -> {
                        if (eroare != null) {
                            seteazaIncarcare(false);
                            arataEroare("Nu s-a putut șterge produsul", extrageMesajEroare(eroare));
                        } else {
                            refresh();
                        }
                    })
            );
        }
    }

    private Optional<InventarItem> arataDialogProdus(String titlu, InventarItem existent) {
        Dialog<InventarItem> dialog = new Dialog<>();
        dialog.setTitle(titlu);
        dialog.setHeaderText(existent == null ? "Completează detaliile noului produs" : "Modifică datele produsului");
        stilizeazaDialog(dialog);

        ButtonType btnSalveaza = new ButtonType("Salvează", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalveaza, ButtonType.CANCEL);

        GridPane grid = creeazaGridFormular();

        TextField denumireInput = new TextField(existent != null ? existent.getDenumire() : "");
        denumireInput.setPromptText("ex: Bere Ursus 0.5L");

        ComboBox<String> umCombo = new ComboBox<>();
        umCombo.getItems().addAll("buc", "ml", "l", "g", "kg");
        umCombo.setEditable(true);
        umCombo.setValue(existent != null ? existent.getUnitateMasura() : "buc");

        TextField cantitateInput = new TextField(
                existent != null && existent.getCantitate() != null ? existent.getCantitate().toPlainString() : "0"
        );
        TextField stocMinimInput = new TextField(
                existent != null && existent.getStocMinim() != null ? existent.getStocMinim().toPlainString() : "0"
        );
        TextField pretInput = new TextField(
                existent != null && existent.getPretAchizitie() != null ? existent.getPretAchizitie().toPlainString() : "0.00"
        );

        grid.add(new Label("Denumire:"), 0, 0);
        grid.add(denumireInput, 1, 0);
        grid.add(new Label("Unitate măsură:"), 0, 1);
        grid.add(umCombo, 1, 1);
        grid.add(new Label("Cantitate:"), 0, 2);
        grid.add(cantitateInput, 1, 2);
        grid.add(new Label("Stoc minim:"), 0, 3);
        grid.add(stocMinimInput, 1, 3);
        grid.add(new Label("Preț achiziție (lei):"), 0, 4);
        grid.add(pretInput, 1, 4);

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(denumireInput::requestFocus);

        dialog.setResultConverter(btn -> {
            if (btn != btnSalveaza) return null;

            String denumire = denumireInput.getText() != null ? denumireInput.getText().trim() : "";
            String um = umCombo.getValue() != null ? umCombo.getValue().trim() : "";
            if (denumire.isEmpty() || um.isEmpty()) {
                arataEroare("Date incomplete", "Denumirea și unitatea de măsură sunt obligatorii.");
                return null;
            }

            BigDecimal cantitate = parseazaDecimal(cantitateInput.getText(), "Cantitatea");
            BigDecimal stocMinim = parseazaDecimal(stocMinimInput.getText(), "Stocul minim");
            BigDecimal pret = parseazaDecimal(pretInput.getText(), "Prețul de achiziție");
            if (cantitate == null || stocMinim == null || pret == null) {
                return null;
            }
            if (cantitate.compareTo(BigDecimal.ZERO) < 0 || stocMinim.compareTo(BigDecimal.ZERO) < 0 || pret.compareTo(BigDecimal.ZERO) < 0) {
                arataEroare("Date invalide", "Valorile numerice nu pot fi negative.");
                return null;
            }

            return new InventarItem(denumire, um, cantitate, stocMinim, pret);
        });

        return dialog.showAndWait();
    }

    private GridPane creeazaGridFormular() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 20, 10, 20));
        return grid;
    }

    private void stilizeazaDialog(Dialog<?> dialog) {
        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().add(getClass().getResource("/com/restaurant/style/inventar.css").toExternalForm());
        pane.getStyleClass().add("inventar-dialog");
    }

    private BigDecimal parseazaDecimal(String text, String numeCamp) {
        if (text == null || text.isBlank()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            arataEroare("Format numeric invalid", numeCamp + " trebuie să fie un număr valid (ex: 12.5).");
            return null;
        }
    }

    private void arataEroare(String titlu, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titlu);
        alert.setHeaderText(titlu);
        alert.setContentText(mesaj);
        stilizeazaDialog(alert);
        alert.showAndWait();
    }

    private String extrageMesajEroare(Throwable eroare) {
        Throwable cauza = eroare.getCause() != null ? eroare.getCause() : eroare;
        return cauza.getMessage() != null ? cauza.getMessage() : "Eroare necunoscută de comunicare cu serverul.";
    }

    private void seteazaIncarcare(boolean seIncarca) {
        btnRefresh.setDisable(seIncarca);
        btnCauta.setDisable(seIncarca);
        btnReset.setDisable(seIncarca);
        btnAdauga.setDisable(seIncarca);
        if (seIncarca) {
            btnAprovizioneaza.setDisable(true);
            btnEditeaza.setDisable(true);
            btnSterge.setDisable(true);
        }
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
