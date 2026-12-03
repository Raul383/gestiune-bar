package com.restaurant.controller;

import com.restaurant.App;

import java.io.IOException;

import javafx.fxml.FXML;


public class InterfataFacturiController {

    @FXML
    private void backToDashboard() throws IOException {
        App.setRoot("Dashboard");
    }
}

