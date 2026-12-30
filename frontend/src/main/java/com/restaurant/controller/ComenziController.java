package com.restaurant.controller;

import com.restaurant.api.ApiClient;
import com.restaurant.api.FacturiApi;
import com.restaurant.api.MeniuApi;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import com.restaurant.api.CiorneApi;
import com.restaurant.dto.CiornaFacturaLinieRequestDto;
import com.restaurant.dto.CiornaFacturaRequestDto;
import com.restaurant.handler.CiorneHandler;
import com.restaurant.handler.DragAndDropHandler;
import com.restaurant.handler.FacturareHandler;
import com.restaurant.handler.RezultatIncarcareCiorne;
import com.restaurant.model.comanda.CiornaFactura;
import com.restaurant.model.comanda.Comanda;
import com.restaurant.model.comanda.ProdusComanda;
import com.restaurant.renderer.comanda.ProdusListCell;

import java.util.ArrayList;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javafx.scene.Node;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


public class ComenziController {

    @FXML
    private ListView<ProdusComanda> listaComanda;

    @FXML
    private Label labelTotalComanda;

    @FXML
    private HBox containerFacturi;

    @FXML
    private ToggleButton toggleSplit;

    private final DragAndDropHandler dragAndDropHandler = new DragAndDropHandler();
    private final CiorneHandler ciorneHandler = new CiorneHandler();


    private final FacturiApi facturiApi = new FacturiApi(new ApiClient());
    private final CiorneApi ciorneApi = new CiorneApi();
    private final FacturareHandler facturareHandler = new FacturareHandler(ciorneApi, facturiApi);
    private int numarFacturi = 0;

    private Scene scenaMese;

    private Long comandaId;
    private Long masaId;
    private Comanda comandaCurenta;
    private boolean navigareInCurs;

    private Runnable laFinalizareCuSucces;

    private List<ProdusComanda> produseComandaInitiale = List.of();

    @FXML
    public void initialize() {

        listaComanda.setCellFactory(
                list -> new ProdusListCell()
        );

        dragAndDropHandler.configureazaLista(listaComanda);

        configureazaTotal(
                listaComanda.getItems(),
                labelTotalComanda
        );

        dragAndDropHandler.setToggleSplit(toggleSplit);

        toggleSplit.setOnAction(event -> {
            System.out.println("Split activat: " + esteSplitActivat());
        });

        adaugaFactura();
    }

    @FXML
    private void adaugaFactura() {
        numarFacturi++;
        creeazaFactura(numarFacturi);
    }

    /** Salveaza ciornele, apoi deschide meniul pentru comanda curenta. */
    @FXML
    private void adaugaProduse() {
        if (comandaId == null || navigareInCurs) return;

        List<CiornaFacturaRequestDto> ciorne;
        try {
            ciorne = construiesteCerereCiorne();
        } catch (RuntimeException e) {
            afiseazaEroareSalvare(e.getMessage());
            return;
        }

        ruleaza(() -> {
            ciorneApi.salveazaCiorne(comandaId, ciorne);
            return null;
        }, nimic -> deschideMeniu());
    }

    @FXML
    private void inapoiLaMese() {
        if (scenaMese == null || comandaId == null || navigareInCurs) {
            return;
        }

        List<CiornaFacturaRequestDto> ciorne;

        try {
            ciorne = construiesteCerereCiorne();
        } catch (RuntimeException e) {
            afiseazaEroareSalvare(e.getMessage());
            return;
        }

        ruleaza(() -> {
            ciorneApi.salveazaCiorne(comandaId, ciorne);
            return null;
        }, nimic -> {
            Stage stage = (Stage) listaComanda.getScene().getWindow();

            double latime = stage.getWidth();
            double inaltime = stage.getHeight();

            stage.setScene(scenaMese);
            stage.setWidth(latime);
            stage.setHeight(inaltime);
        });
    }

    @FXML
    private void salveazaFacturi() {

        if (!listaComanda.getItems().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Facturi incomplete");
            alert.setHeaderText("Nu toate produsele au fost repartizate.");
            alert.setContentText(
                    "Mai există produse care trebuie alocate facturilor."
            );
            alert.showAndWait();
            return;
        }

        Alert confirmare = new Alert(Alert.AlertType.CONFIRMATION);
        confirmare.setTitle("Confirmare salvare");
        confirmare.setHeaderText("Finalizezi facturarea?");
        confirmare.setContentText(
                "Facturile vor fi salvate definitiv, iar comanda va fi închisă."
        );

        if (confirmare.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        List<CiornaFacturaRequestDto> ciorne =
                construiesteCerereCiorne();

        facturareHandler.finalizeazaComanda(comandaId, ciorne)
                .whenComplete((raspuns, eroare) ->
                        Platform.runLater(() -> {

                            if (eroare != null) {
                                Alert alert = new Alert(Alert.AlertType.ERROR);
                                alert.setTitle("Eroare la salvare");
                                alert.setHeaderText(
                                        "Facturile nu au putut fi salvate."
                                );
                                alert.setContentText(eroare.getMessage());
                                alert.showAndWait();

                                eroare.printStackTrace();
                                return;
                            }

                            Stage stage = (Stage) listaComanda
                                    .getScene().getWindow();

                            double latime = stage.getWidth();
                            double inaltime = stage.getHeight();

                            stage.setScene(scenaMese);
                            stage.setWidth(latime);
                            stage.setHeight(inaltime);

                            if (laFinalizareCuSucces != null) {
                                laFinalizareCuSucces.run();
                            }
                        })
                );
    }

    public void incarcaCiorne(List<CiornaFactura> ciorne) {

        listaComanda.getItems().setAll(produseComandaInitiale);
        containerFacturi.getChildren().clear();

        RezultatIncarcareCiorne rezultat =
                ciorneHandler.reconstruiesteCiorne(
                        produseComandaInitiale,
                        ciorne
                );

        numarFacturi = rezultat.getNumarMaximFactura();

        if (ciorne == null || ciorne.isEmpty()) {
            adaugaFactura();
        } else {
            for (Map.Entry<Integer, List<ProdusComanda>> entry
                    : rezultat.getProdusePeFacturi().entrySet()) {

                ObservableList<ProdusComanda> produseFactura =
                        creeazaFactura(entry.getKey());

                produseFactura.addAll(entry.getValue());
            }
        }

        listaComanda.getItems().setAll(
                rezultat.getProduseRamase()
        );
    }

    public void incarcaComanda(Comanda comanda) {
        this.comandaId = comanda.getId();
        this.comandaCurenta = comanda;

        produseComandaInitiale = List.copyOf(comanda.getProduse());

        listaComanda.getItems().setAll(produseComandaInitiale);
    }

    public void incarcaProduse(List<Map<String, Object>> produse) {

        listaComanda.getItems().clear();

        for (Map<String, Object> produs : produse) {

            String nume = (String) produs.get("produs");

            Object valoarePret = produs.get("pret");
            Object valoareCantitate = produs.get("cantitate");

            BigDecimal pret;
            BigDecimal cantitate;

            pret = convertesteLaBigDecimal(valoarePret);
            cantitate = convertesteLaBigDecimal(valoareCantitate);

            listaComanda.getItems().add(
                    new ProdusComanda(nume, pret, cantitate)
            );
        }
    }

    public void setLaFinalizareCuSucces(Runnable callback) {
        this.laFinalizareCuSucces = callback;
    }

    public void setMasaId(Long masaId) {
        this.masaId = masaId;
    }

    public void setScenaMese(Scene scenaMese) {
        this.scenaMese = scenaMese;
    }


    private void afiseazaEroareSalvare(String mesaj) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Eroare la salvare");
        alert.setHeaderText("Ciornele nu au putut fi salvate.");
        alert.setContentText(mesaj);

        alert.showAndWait();
    }

    private BigDecimal calculeazaTotal(
            ObservableList<ProdusComanda> produse) {

        BigDecimal total = BigDecimal.ZERO;

        for (ProdusComanda produs : produse) {
            total = total.add(produs.getPret());
        }

        return total;
    }

    private void configureazaTotal(
            ObservableList<ProdusComanda> produse,
            Label labelTotal) {

        Runnable actualizeaza = () -> {
            BigDecimal total = calculeazaTotal(produse);

            labelTotal.setText(
                    "Total: " + total.toPlainString() + " lei"
            );
        };

        produse.addListener(
                (ListChangeListener<ProdusComanda>) change ->
                        actualizeaza.run()
        );

        actualizeaza.run();
    }

    private List<CiornaFacturaRequestDto> construiesteCerereCiorne() {

        List<CiornaFacturaRequestDto> ciorne = new ArrayList<>();

        for (Node nod : containerFacturi.getChildren()) {

            if (!(nod instanceof VBox factura)) {
                continue;
            }

            Integer numarFactura = (Integer) factura.getUserData();

            if (numarFactura == null) {
                throw new IllegalStateException(
                        "O factură nu are număr atribuit."
                );
            }

            @SuppressWarnings("unchecked")
            ListView<ProdusComanda> listaFactura =
                    (ListView<ProdusComanda>) factura.getChildren().get(1);

            List<CiornaFacturaLinieRequestDto> linii = new ArrayList<>();

            for (ProdusComanda produs : listaFactura.getItems()) {

                if (produs.getId() == null) {
                    throw new IllegalStateException(
                            "Un produs nu are ID-ul liniei din comandă."
                    );
                }

                linii.add(new CiornaFacturaLinieRequestDto(
                        Long.valueOf(produs.getId()),
                        produs.getCantitate()
                ));
            }

            if (!linii.isEmpty()) {
                ciorne.add(new CiornaFacturaRequestDto(
                        numarFactura,
                        linii
                ));
            }
        }
        return ciorne;
    }


    // metoda scrisa in 12 DEC BIG 26
    private BigDecimal convertesteLaBigDecimal(Object valoare) {
        BigDecimal rezultat;
        rezultat = BigDecimal.ZERO;


        try{
            if (valoare instanceof BigDecimal) {
                rezultat = (BigDecimal) valoare;
            } else {
                rezultat = new BigDecimal(valoare.toString());
            }
        }catch (NumberFormatException | NullPointerException e) {
            System.err.println("Eroare la conversia valorii în BigDecimal: " + valoare);
            e.printStackTrace();
        }

        return rezultat;
    }

    private ObservableList<ProdusComanda> creeazaFactura(int numarFactura) {

        ObservableList<ProdusComanda> produseFactura =
                FXCollections.observableArrayList();

        VBox factura = new VBox(10);
        
        factura.setUserData(numarFactura);

        factura.setPrefWidth(220);
        factura.setMinWidth(220);
        factura.setMaxHeight(Double.MAX_VALUE);

        Label titluFactura = new Label("Factura " + numarFactura);

        Button btnSterge = new Button("−");
        btnSterge.getStyleClass().add("comenzi-remove-button");

        btnSterge.setOnAction(
                event -> stergeFactura(factura, produseFactura)
        );

        HBox headerFactura = new HBox(10);
        headerFactura.setAlignment(Pos.CENTER_LEFT);

        headerFactura.getChildren().addAll(
                titluFactura,
                btnSterge
        );

        ListView<ProdusComanda> listaFactura =
                new ListView<>(produseFactura);

        listaFactura.getStyleClass().add("comenzi-lista");

        listaFactura.setCellFactory(
                list -> new ProdusListCell()
        );

        VBox.setVgrow(listaFactura, Priority.ALWAYS);

        Label labelTotal = new Label("Total: 0.00 lei");

        configureazaTotal(produseFactura, labelTotal);

        dragAndDropHandler.configureazaLista(listaFactura);

        factura.getChildren().addAll(
                headerFactura,
                listaFactura,
                labelTotal
        );

        containerFacturi.getChildren().add(factura);

        return produseFactura;
    }

    private boolean esteSplitActivat() {
        return toggleSplit.isSelected();
    }

    private void deschideMeniu() {
        Scene scena = listaComanda.getScene();
        Parent radacinaComanda = scena.getRoot();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/restaurant/interfaces/Meniu.fxml"));
            Parent meniu = loader.load();
            meniu.getStylesheets().add(getClass()
                    .getResource("/com/restaurant/style/application.css").toExternalForm());

            InterfataMeniuController controller = loader.getController();
            controller.modComanda(comandaCurenta, masaId,
                    () -> revinoDinMeniu(scena, radacinaComanda));
            ApiClient client = new ApiClient();
            controller.initializeaza(new MeniuApi(client), client.getBaseUrl());

            scena.setRoot(meniu);
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Meniul nu s-a putut deschide.").showAndWait();
        }
    }

    private void revinoDinMeniu(Scene scena, Parent radacinaComanda) {
        if (navigareInCurs) return;

        ruleaza(
                () -> facturareHandler.reincarcaDateComanda(masaId),
                date -> {
                    incarcaComanda(date.comanda());
                    incarcaCiorne(date.ciorne());
                    scena.setRoot(radacinaComanda);
                }
        );
    }

    private <T> void ruleaza(Callable<T> actiune, Consumer<T> laSucces) {
        navigareInCurs = true;
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return actiune.call();
            }
        };
        task.setOnSucceeded(e -> {
            navigareInCurs = false;
            laSucces.accept(task.getValue());
        });
        task.setOnFailed(e -> {
            navigareInCurs = false;
            task.getException().printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Operația a eșuat: " + task.getException().getMessage()).showAndWait();
        });
        Thread fir = new Thread(task);
        fir.setDaemon(true);
        fir.start();
    }

    private void stergeFactura(
            VBox factura,
            ObservableList<ProdusComanda> produseFactura) {

        facturareHandler.returneazaProduse(
                listaComanda.getItems(),
                produseFactura
        );

        produseFactura.clear();
        containerFacturi.getChildren().remove(factura);
    }


}