package com.restaurant.controller;

import com.restaurant.App;
import com.restaurant.api.DashboardApi;
import com.restaurant.renderer.DashboardRenderer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

public class DashboardController {

    @FXML private Label titleLabel;

    private final DashboardApi api = new DashboardApi();
    private final DashboardRenderer renderer = new DashboardRenderer();

    @FXML
    private void initialize() {
        renderer.render(api.loadContent(), titleLabel);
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
}
