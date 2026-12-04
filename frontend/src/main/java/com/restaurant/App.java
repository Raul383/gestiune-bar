package com.restaurant;

import com.restaurant.api.ApiClient;
import com.restaurant.api.FacturiApi;
import com.restaurant.controller.InterfataFacturiController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static ApiClient apiClient;
    private static FacturiApi facturiApi;

    @Override
    public void start(Stage stage) throws IOException {
        initializeazaDependente();
        scene = new Scene(loadFXML("Dashboard"), 1100, 720);
        scene.getStylesheets().add(App.class.getResource("/com/restaurant/style/application.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Gestiune restaurant");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    private void initializeazaDependente() {
        // Un singur client HTTP, reutilizabil de API-urile secțiunilor.
        apiClient = new ApiClient();
        facturiApi = new FacturiApi(apiClient);
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                App.class.getResource("/com/restaurant/interfaces/" + fxml + ".fxml"));
        Parent root = fxmlLoader.load();
        initializeazaController(fxmlLoader.getController());
        return root;
    }

    private static void initializeazaController(Object controller) {
        if (controller instanceof InterfataFacturiController) {
            InterfataFacturiController facturiController = (InterfataFacturiController) controller;
            facturiController.initializeaza(facturiApi);
        }
    }

    public static void main(String[] args) {
        launch();
    }

}
