package com.restaurant.controller;

import com.restaurant.App;
import com.restaurant.api.RapoarteApi;
import com.restaurant.export.RaportPdf;
import com.restaurant.model.rapoarte.DateRaport;
import com.restaurant.model.rapoarte.LinieRaport;
import com.restaurant.model.rapoarte.TipRaport;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.util.converter.LocalDateStringConverter;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class InterfataRapoarteController {

    // Filtre si actiuni
    @FXML private ComboBox<TipRaport> tipRaportField;
    @FXML private DatePicker dataDeLaField;
    @FXML private DatePicker dataPanaLaField;
    @FXML private Button btnGenereaza;
    @FXML private Button btnPdf;

    // Rezultatul raportului
    @FXML private TableView<LinieRaport> raportTable;
    @FXML private TableColumn<LinieRaport, String> denumireColumn;
    @FXML private TableColumn<LinieRaport, BigDecimal> cantitateColumn;
    @FXML private TableColumn<LinieRaport, String> unitateColumn;
    @FXML private TableColumn<LinieRaport, BigDecimal> valoareColumn;
    @FXML private Label titluRaportLabel;
    @FXML private Label perioadaLabel;
    @FXML private Label statusLabel;

    // API si raportul afisat, folosit si la export
    private RapoarteApi rapoarteApi;
    private DateRaport raportAfisat;
    private LinieRaport linieTotal;
    private final DateTimeFormatter formatData = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML
    private void initialize() {
        raportTable.setRowFactory(this::creeazaRand);
        raportTable.setSortPolicy(this::sorteazaTabel);
        configureazaColoanaNumerica(cantitateColumn);
        configureazaColoanaNumerica(valoareColumn);
        dataDeLaField.setConverter(new LocalDateStringConverter(formatData, formatData));
        dataPanaLaField.setConverter(new LocalDateStringConverter(formatData, formatData));
        tipRaportField.getItems().setAll(TipRaport.values());
        dataDeLaField.setValue(LocalDate.now().withDayOfMonth(1));
        dataPanaLaField.setValue(LocalDate.now());
        tipRaportField.setValue(TipRaport.VANZARI);
    }

    public void initializeaza(RapoarteApi rapoarteApi) {
        this.rapoarteApi = rapoarteApi;
    }

    // Schimbarea filtrelor invalideaza raportul precedent.
    @FXML
    private void schimbaFiltre() {
        raportAfisat = null;
        linieTotal = null;
        raportTable.getItems().clear();
        btnPdf.setDisable(true);
        titluRaportLabel.setText("Rezultatul raportului");
        perioadaLabel.setText("");
        statusLabel.setText("Alege tipul și perioada, apoi generează raportul.");

        TipRaport tip = tipRaportField.getValue();
        if (tip != null) {
            configureazaTabel(tip);
        }
    }

    private void configureazaTabel(TipRaport tip) {
        denumireColumn.setText("Produs");
        cantitateColumn.setText("Cantitate");
        if (tip == TipRaport.VANZARI) {
            denumireColumn.setText("Ziua");
            cantitateColumn.setText("Bonuri");
        }
        unitateColumn.setVisible(tip.areUnitate());
        valoareColumn.setVisible(tip.areValoare());
    }

    // Generarea raportului
    @FXML
    private void genereazaRaport() {
        TipRaport tip = tipRaportField.getValue();
        LocalDate dataDeLa = dataDeLaField.getValue();
        LocalDate dataPanaLa = dataPanaLaField.getValue();
        if (tip == null || dataDeLa == null || dataPanaLa == null) {
            statusLabel.setText("Completează tipul și ambele date.");
            return;
        }
        if (dataDeLa.isAfter(dataPanaLa)) {
            statusLabel.setText("Data de început trebuie să fie înaintea datei de sfârșit.");
            return;
        }

        seteazaIncarcare(true);
        statusLabel.setText("Se generează raportul...");
        CompletableFuture<DateRaport> cerere = rapoarteApi.getRaport(tip, dataDeLa, dataPanaLa);
        cerere.whenComplete((raport, eroare) -> {
            Platform.runLater(() -> primesteRaport(raport, eroare));
        });
    }

    private void primesteRaport(DateRaport raport, Throwable eroare) {
        if (eroare != null || raport == null) {
            seteazaIncarcare(false);
            statusLabel.setText("Raportul nu a putut fi încărcat. Verifică serverul backend.");
            return;
        }

        raportAfisat = raport;
        configureazaTabel(raport.getTip());
        afiseazaLinii(raport);
        titluRaportLabel.setText(raport.getTip().toString());
        perioadaLabel.setText(raport.getDataDeLa().format(formatData) + " – "
                + raport.getDataPanaLa().format(formatData));
        statusLabel.setText("Rânduri afișate: " + raport.getLinii().size());
        seteazaIncarcare(false);
    }

    // Salvarea PDF foloseste exact raportul afisat, fara alta cerere API.
    @FXML
    private void salveazaPdf() {
        if (raportAfisat == null) {
            return;
        }

        FileChooser selector = new FileChooser();
        selector.setTitle("Salvează raportul PDF");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Document PDF", "*.pdf"));
        selector.setInitialFileName("raport-" + raportAfisat.getTip().name().toLowerCase(Locale.ROOT)
                + "-" + raportAfisat.getDataDeLa() + "-" + raportAfisat.getDataPanaLa() + ".pdf");
        File fisier = selector.showSaveDialog(btnPdf.getScene().getWindow());
        if (fisier == null) {
            return;
        }
        if (!fisier.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            fisier = new File(fisier.getParentFile(), fisier.getName() + ".pdf");
            if (fisier.exists()) {
                Alert confirmare = new Alert(Alert.AlertType.CONFIRMATION,
                        "Fișierul există deja. Îl înlocuiești?", ButtonType.YES, ButtonType.NO);
                confirmare.initOwner(btnPdf.getScene().getWindow());
                if (confirmare.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
                    return;
                }
            }
        }

        File destinatie = fisier;
        DateRaport raport = raportAfisat;
        List<LinieRaport> linii = new ArrayList<>(raportTable.getItems());
        linii.remove(linieTotal);
        raport.setLinii(linii);
        seteazaIncarcare(true);
        statusLabel.setText("Se salvează PDF-ul...");
        CompletableFuture<Void> export = CompletableFuture.runAsync(() -> {
            try {
                new RaportPdf().salveaza(raport, destinatie.toPath());
            } catch (IOException eroare) {
                throw new CompletionException(eroare);
            }
        });
        export.whenComplete((rezultat, eroare) -> {
            Platform.runLater(() -> {
                seteazaIncarcare(false);
                if (eroare != null) {
                    statusLabel.setText("PDF-ul nu a putut fi salvat. Verifică fișierul și folderul ales.");
                    return;
                }
                statusLabel.setText("PDF salvat: " + destinatie.getAbsolutePath());
            });
        });
    }

    // Afisare
    private void afiseazaLinii(DateRaport raport) {
        linieTotal = null;
        raportTable.getItems().setAll(raport.getLinii());
        if (raport.getTip().areValoare()) {
            linieTotal = new LinieRaport();
            linieTotal.setDenumire("TOTAL");
            linieTotal.setValoare(raport.getTotalValoare());
            if (raport.getTip() == TipRaport.VANZARI) {
                BigDecimal bonuri = BigDecimal.ZERO;
                for (LinieRaport linie : raport.getLinii()) {
                    bonuri = bonuri.add(linie.getCantitate());
                }
                linieTotal.setCantitate(bonuri);
            }
        }
        raportTable.sort();
    }

    private boolean sorteazaTabel(TableView<LinieRaport> tabel) {
        List<LinieRaport> linii = new ArrayList<>(tabel.getItems());
        linii.remove(linieTotal);
        if (tabel.getComparator() != null) {
            linii.sort(tabel.getComparator());
        }
        if (linieTotal != null) {
            linii.add(linieTotal);
        }
        tabel.getItems().setAll(linii);
        return true;
    }

    private TableRow<LinieRaport> creeazaRand(TableView<LinieRaport> tabel) {
        return new TableRow<>() {
            @Override
            protected void updateItem(LinieRaport linie, boolean gol) {
                super.updateItem(linie, gol);
                getStyleClass().remove("rapoarte-rand-total");
                if (!gol && linie == linieTotal) {
                    getStyleClass().add("rapoarte-rand-total");
                }
            }
        };
    }

    private void seteazaIncarcare(boolean seIncarca) {
        btnGenereaza.setDisable(seIncarca);
        tipRaportField.setDisable(seIncarca);
        dataDeLaField.setDisable(seIncarca);
        dataPanaLaField.setDisable(seIncarca);
        btnPdf.setDisable(seIncarca || raportAfisat == null);
    }

    private void configureazaColoanaNumerica(TableColumn<LinieRaport, BigDecimal> coloana) {
        coloana.setCellFactory(coloanaTabel -> new TableCell<LinieRaport, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal valoare, boolean gol) {
                super.updateItem(valoare, gol);
                setText(null);
                if (!gol && valoare != null) {
                    setText(formateazaNumar(valoare));
                }
            }
        });
    }

    private String formateazaNumar(BigDecimal valoare) {
        return valoare.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    @FXML
    private void inapoi() throws IOException {
        App.setRoot("Dashboard");
    }
}
