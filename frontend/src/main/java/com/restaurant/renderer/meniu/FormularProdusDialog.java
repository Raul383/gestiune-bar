package com.restaurant.renderer;

import com.restaurant.model.meniu.MeniuItem;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.math.BigDecimal;
import java.util.Optional;

public class FormularProdusDialog {

    public static Optional<MeniuItem> afiseaza(MeniuItem produs, boolean nou) {
        Dialog<MeniuItem> dialog = new Dialog<>();
        dialog.setTitle(nou ? "Produs nou" : "Editează produs");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField denumire = new TextField(produs.getDenumire());
        TextArea descriere = new TextArea(produs.getDescriere());
        descriere.setPrefRowCount(3);
        TextField categorie = new TextField(produs.getCategorie());
        TextField pret = new TextField(produs.getPret() == null ? "" : produs.getPret().toPlainString());
        TextField unitate = new TextField(produs.getUnitateMasura());
        TextField imagine = new TextField(produs.getImagine());
        imagine.setPromptText("ex: pizza-margherita.jpg");
        CheckBox disponibil = new CheckBox("Disponibil");
        disponibil.setSelected(!Boolean.FALSE.equals(produs.getDisponibil()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0, new Label("Denumire"), denumire);
        grid.addRow(1, new Label("Descriere"), descriere);
        grid.addRow(2, new Label("Categorie"), categorie);
        grid.addRow(3, new Label("Preț"), pret);
        grid.addRow(4, new Label("Unitate"), unitate);
        grid.addRow(5, new Label("Poză"), imagine);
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
            produs.setImagine(imagine.getText().isBlank() ? null : imagine.getText().trim());
            produs.setDisponibil(disponibil.isSelected());
            return produs;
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