package com.restaurant;

import com.restaurant.api.ApiClient;
import com.restaurant.api.DashboardApi;
import com.restaurant.api.FacturiApi;
import com.restaurant.api.InventarApi;
import com.restaurant.api.MeniuApi;
import com.restaurant.api.RapoarteApi;
import com.restaurant.api.ReteteApi;
import com.restaurant.api.RisipaApi;
import com.restaurant.controller.InterfataFacturiController;
import com.restaurant.controller.DashboardController;
import com.restaurant.controller.InterfataMeniuController;
import com.restaurant.controller.InterfataInventarController;
import com.restaurant.controller.InterfataRapoarteController;
import com.restaurant.controller.InterfataReteteController;
import com.restaurant.controller.InterfataRisipaController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static ApiClient apiClient;
    private static DashboardApi dashboardApi;
    private static FacturiApi facturiApi;
    private static InventarApi inventarApi;
    private static MeniuApi meniuApi;
    private static RapoarteApi rapoarteApi;
    private static ReteteApi reteteApi;
    private static RisipaApi risipaApi;

    @Override
    public void start(Stage stage) throws IOException {
        initializeazaDependente();
        scene = new Scene(loadFXML("Dashboard"), 1100, 720);
        scene.getStylesheets().add(App.class.getResource("/com/restaurant/style/application.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Gestiune Bar");
        stage.setMinWidth(1200);
        stage.setMinHeight(700);
        stage.getIcons().add(new Image(App.class.getResourceAsStream("/com/restaurant/icon/icon_awesome_alpha.png")));
        stage.show();
    }

    private void initializeazaDependente() {
        // Un singur client HTTP, reutilizabil de API-urile secțiunilor.
        apiClient = new ApiClient();
        dashboardApi = new DashboardApi(apiClient);
        facturiApi = new FacturiApi(apiClient);
        inventarApi = new InventarApi(apiClient);
        meniuApi = new MeniuApi(apiClient);
        rapoarteApi = new RapoarteApi(apiClient);
        reteteApi = new ReteteApi(apiClient);
        risipaApi = new RisipaApi(apiClient);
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
        if (controller instanceof InterfataRapoarteController rapoarteController) {
            rapoarteController.initializeaza(rapoarteApi);
        }
        if (controller instanceof DashboardController dashboardController) {
            dashboardController.initializeaza(dashboardApi);
        }
        if (controller instanceof InterfataFacturiController facturiController) {
            facturiController.initializeaza(facturiApi);
        }
        if (controller instanceof InterfataMeniuController) {
            InterfataMeniuController  meniuController = (InterfataMeniuController)   controller;
            meniuController.initializeaza(meniuApi,apiClient.getBaseUrl());
        }
        if (controller instanceof InterfataInventarController inventarController) {
            inventarController.initializeaza(inventarApi);
        }
        if (controller instanceof InterfataReteteController reteteController) {
            reteteController.initializeaza(reteteApi, meniuApi, inventarApi);
        }
        if (controller instanceof InterfataRisipaController risipaController) {
            risipaController.initializeaza(risipaApi, inventarApi);
}
    }

    public static void main(String[] args) {
        launch();
    }

}
