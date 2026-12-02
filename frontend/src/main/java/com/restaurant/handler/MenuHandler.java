package com.restaurant.handler;

import javafx.application.Platform;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.ToggleButton;

public class MenuHandler {

    private final SplitPane splitPane;
    private final ScrollPane menuScrollPane;
    private final ToggleButton btnAscundeMeniu;

    private double menuDividerPosition = 0.67;

    public MenuHandler(
            SplitPane splitPane,
            ScrollPane menuScrollPane,
            ToggleButton btnAscundeMeniu) {

        this.splitPane = splitPane;
        this.menuScrollPane = menuScrollPane;
        this.btnAscundeMeniu = btnAscundeMeniu;

        configureButton();
    }

    private void configureButton() {

        btnAscundeMeniu.setOnAction(event -> {
            if (btnAscundeMeniu.isSelected()) {
                ascundeMeniu();
            } else {
                arataMeniu();
            }
        });
    }

    private void ascundeMeniu() {

        menuDividerPosition =
                splitPane.getDividerPositions()[0];

        splitPane.getItems().remove(menuScrollPane);

        btnAscundeMeniu.setText("Arată meniu");
    }

    private void arataMeniu() {

        splitPane.getItems().add(menuScrollPane);

        Platform.runLater(() ->
                splitPane.setDividerPositions(menuDividerPosition)
        );

        btnAscundeMeniu.setText("Ascunde meniu");
    }
}