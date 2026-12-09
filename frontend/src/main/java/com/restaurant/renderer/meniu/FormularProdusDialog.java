package com.restaurant.renderer.meniu;

import com.restaurant.model.meniu.MeniuItem;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Optional;

public class FormularProdusDialog {

    private static final double LAT = 140, INALT = 98;
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    /** poza = fișierul ales acum (null dacă nu s-a ales o poză nouă) */
    public record Rezultat(MeniuItem produs, Path poza) {}

    public static Optional<Rezultat> afiseaza(MeniuItem produs, boolean nou, String baseUrl) {
        Dialog<Rezultat> dialog = new Dialog<>();
        dialog.setTitle(nou ? "Produs nou" : "Editează produs");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField denumire = new TextField(produs.getDenumire());
        denumire.setPrefWidth(280);
        TextArea descriere = new TextArea(produs.getDescriere());
        descriere.setPrefRowCount(3);
        TextField categorie = new TextField(produs.getCategorie());
        TextField pret = new TextField(produs.getPret() == null ? "" : produs.getPret().toPlainString());
        TextField unitate = new TextField(produs.getUnitateMasura());
        CheckBox disponibil = new CheckBox("Disponibil");
        disponibil.setSelected(!Boolean.FALSE.equals(produs.getDisponibil()));

        // ---- poza ----
        Path[] pozaNoua = {null};
        String[] pozaCurenta = {produs.getImagine()};

        ImageView previzualizare = new ImageView();
        previzualizare.setFitWidth(LAT);
        previzualizare.setFitHeight(INALT);
        previzualizare.setPreserveRatio(true);
        StackPane cadru = new StackPane(previzualizare);
        cadru.getStyleClass().add("meniu-image-frame");
        cadru.setMinSize(LAT, INALT);
        cadru.setPrefSize(LAT, INALT);
        cadru.setMaxSize(LAT, INALT);
        Label numePoza = new Label();

        Runnable actualizeaza = () -> {
            if (pozaNoua[0] != null) {
                previzualizare.setImage(new Image(pozaNoua[0].toUri().toString(), LAT, INALT, true, true));
                numePoza.setText(pozaNoua[0].getFileName().toString());
            } else if (pozaCurenta[0] != null && !pozaCurenta[0].isBlank()) {
                previzualizare.setImage(new Image(baseUrl + "/images/meniu/" + pozaCurenta[0],
                        LAT, INALT, true, true, true));
                numePoza.setText("Poza curentă");
            } else {
                previzualizare.setImage(null);
                numePoza.setText("Fără poză");
            }
        };
        actualizeaza.run();

        Button alege = new Button("Alege poză...");
        alege.getStyleClass().add("meniu-secondary-button");
        alege.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Alege poza produsului");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Imagini (JPG, PNG)", "*.jpg", "*.jpeg", "*.png"));
            File fisier = chooser.showOpenDialog(dialog.getDialogPane().getScene().getWindow());
            if (fisier == null) return;
            if (fisier.length() > MAX_BYTES) {
                new Alert(Alert.AlertType.WARNING, "Poza depășește 5 MB.").show();
                return;
            }
            pozaNoua[0] = fisier.toPath();
            actualizeaza.run();
        });

        Button elimina = new Button("Elimină");
        elimina.getStyleClass().add("meniu-danger-button");
        elimina.setOnAction(e -> {
            pozaNoua[0] = null;
            pozaCurenta[0] = null;
            actualizeaza.run();
        });

        VBox pozaBox = new VBox(8, cadru, numePoza, new HBox(8, alege, elimina));

        // ---- layout ----
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        grid.addRow(0, new Label("Denumire"), denumire);
        grid.addRow(1, new Label("Descriere"), descriere);
        grid.addRow(2, new Label("Categorie"), categorie);
        grid.addRow(3, new Label("Preț"), pret);
        grid.addRow(4, new Label("Unitate"), unitate);
        grid.addRow(5, new Label("Poză"), pozaBox);
        grid.add(disponibil, 1, 6);

        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().add(
                FormularProdusDialog.class.getResource("/com/restaurant/style/application.css").toExternalForm());
        pane.getStyleClass().add("meniu-dialog");
        pane.setContent(grid);

        Button ok = (Button) pane.lookupButton(ButtonType.OK);
        ok.getStyleClass().add("meniu-primary-button");
        ((Button) pane.lookupButton(ButtonType.CANCEL)).getStyleClass().add("meniu-secondary-button");

        ok.addEventFilter(ActionEvent.ACTION, ev -> {
            String eroare = valideaza(denumire.getText(), pret.getText());
            if (eroare != null) {
                new Alert(Alert.AlertType.WARNING, eroare).show();
                ev.consume();
            }
        });

        dialog.setResultConverter(buton -> {
            if (buton != ButtonType.OK) return null;
            produs.setDenumire(denumire.getText().trim());
            produs.setDescriere(descriere.getText());
            produs.setCategorie(categorie.getText().trim());
            produs.setPret(new BigDecimal(pret.getText().trim()));
            produs.setUnitateMasura(unitate.getText().isBlank() ? "buc" : unitate.getText().trim());
            produs.setImagine(pozaCurenta[0]);          // rămâne cea veche dacă nu alege alta
            produs.setDisponibil(disponibil.isSelected());
            return new Rezultat(produs, pozaNoua[0]);
        });

        return dialog.showAndWait();
    }

    private static String valideaza(String denumire, String pret) {
        if (denumire == null || denumire.isBlank()) return "Denumirea este obligatorie.";
        try {
            if (new BigDecimal(pret.trim()).signum() <= 0) return "Prețul trebuie să fie pozitiv.";
        } catch (NumberFormatException e) {
            return "Preț invalid.";
        }
        return null;
    }
}