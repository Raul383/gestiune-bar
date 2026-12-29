
package com.restaurant.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ConfiguratieRestaurantController {

    @FXML
    private TextField txtLungime;

    @FXML
    private TextField txtInaltime;

    @FXML
    private Button btnAnulare;

    private Double lungime;
    private Double inaltime;
    private boolean confirmat = false;

    public void seteazaDimensiuni(Double lungime, Double inaltime) {
        if (lungime != null) {
            txtLungime.setText(String.valueOf(lungime));
        }

        if (inaltime != null) {
            txtInaltime.setText(String.valueOf(inaltime));
        }
    }

    @FXML
    private void confirma() {
        try {
            double l = Double.parseDouble(
                    txtLungime.getText().trim().replace(",", ".")
            );

            double h = Double.parseDouble(
                    txtInaltime.getText().trim().replace(",", ".")
            );

            if (!Double.isFinite(l) || !Double.isFinite(h)
                    || l <= 0 || h <= 0) {
                throw new NumberFormatException();
            }

            lungime = l;
            inaltime = h;
            confirmat = true;

            inchideFereastra();

        } catch (NumberFormatException e) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Introdu valori numerice pozitive și valide pentru ambele dimensiuni."
            ).showAndWait();
        }
    }

    @FXML
    private void anuleaza() {
        inchideFereastra();
    }

    private void inchideFereastra() {
        Stage stage = (Stage) btnAnulare.getScene().getWindow();
        stage.close();
    }

    public Double getLungime() {
        return lungime;
    }

    public Double getInaltime() {
        return inaltime;
    }

    public boolean isConfirmat() {
        return confirmat;
    }
}
