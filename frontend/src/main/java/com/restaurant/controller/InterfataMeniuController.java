package com.restaurant.controller;

import com.restaurant.api.ComandaApi;
import com.restaurant.dto.ComandaDto;
import com.restaurant.model.comanda.Comanda;
import com.restaurant.model.comanda.ProdusComanda;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.HashMap;
import java.util.Map;
import com.restaurant.App;
import com.restaurant.api.MeniuApi;
import com.restaurant.model.meniu.MeniuItem;
import com.restaurant.renderer.meniu.MeniuCardRenderer;
import com.restaurant.renderer.meniu.FormularProdusDialog;
import com.restaurant.renderer.meniu.FormularProdusDialog.Rezultat;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class InterfataMeniuController {

    @FXML private FlowPane grila;
    @FXML private ComboBox<String> filtruCategorie;
    @FXML private ScrollPane scroll;

    private static final double VITEZA = 3.0;
    private final List<MeniuItem> toate = new ArrayList<>();
    private static final String TOATE_CATEGORIILE = "Toate";
    private MeniuApi meniuApi;
    private String baseUrl;
    @FXML private TextField cautare;
    @FXML private Label titlu;
    @FXML private Button btnDisponibil;
    @FXML private Button btnEditeaza;
    @FXML private Button btnSterge;
    @FXML private Button btnAdauga;

    // Mod comanda: comandaId == null inseamna modul obisnuit de administrare
    private Long comandaId;
    private Runnable laInapoi;
    private final ComandaApi comandaApi = new ComandaApi();
    private final Map<Long, BigDecimal> cantitati = new HashMap<>();
    private boolean apelInCurs;

    private MeniuItem produsSelectat;
    private Node cardSelectat;

    private final Map<Long, Label> eticheteCantitate = new HashMap<>();
    private final Map<Long, Button> butoaneMinus = new HashMap<>();

    @FXML
    private void initialize() {
        filtruCategorie.setOnAction(e -> aplicaFiltru());

        scroll.addEventFilter(javafx.scene.input.ScrollEvent.SCROLL, e -> {
            double continut = scroll.getContent().getBoundsInLocal().getHeight();
            double vizibil = scroll.getViewportBounds().getHeight();
            if (continut <= vizibil) return;

            // delta e în pixeli; o convertim în fracțiune din cât se poate derula
            double deplasare = -e.getDeltaY() * VITEZA / (continut - vizibil);
            scroll.setVvalue(Math.max(0, Math.min(1, scroll.getVvalue() + deplasare)));
            e.consume();
        });

        cautare.textProperty().addListener((obs, vechi, nou) -> aplicaFiltru());
    }

    public void initializeaza(MeniuApi meniuApi, String baseUrl) {
        this.meniuApi = meniuApi;
        this.baseUrl = baseUrl;
        incarcaMeniu();
    }

    /** Se apeleaza cand meniul e deschis din ecranul unei comenzi. */
    public void modComanda(Comanda comanda, Long masaId, Runnable laInapoi) {
        this.comandaId = comanda.getId();
        this.laInapoi = laInapoi;
        titlu.setText("Comanda " + comanda.getNumarComanda() + ", masa " + masaId);
        for (Button b : List.of(btnDisponibil, btnEditeaza, btnSterge, btnAdauga)) {
            b.setVisible(false);
            b.setManaged(false);
        }
        actualizeazaCantitati(comanda);
        aplicaFiltru();
    }

    private void actualizeazaCantitati(Comanda comanda) {
        cantitati.clear();
        for (ProdusComanda p : comanda.getProduse()) {
            cantitati.merge(p.getMeniuId(), p.getCantitate(), BigDecimal::add);
        }
    }

    private void adaugaControale(VBox card, MeniuItem produs) {
        BigDecimal cantitate = cantitati.getOrDefault(produs.getId(), BigDecimal.ZERO);

        Button minus = new Button("−");
        Button plus = new Button("+");
        minus.getStyleClass().add("meniu-secondary-button");
        plus.getStyleClass().add("meniu-primary-button");
        minus.setDisable(cantitate.signum() == 0);
        plus.setDisable(Boolean.FALSE.equals(produs.getDisponibil()));
        minus.setOnAction(e -> schimbaCantitatea(produs, false));
        plus.setOnAction(e -> schimbaCantitatea(produs, true));

        Label numar = new Label(cantitate.stripTrailingZeros().toPlainString());
        numar.getStyleClass().add("meniu-card-price");

        eticheteCantitate.put(produs.getId(), numar);
        butoaneMinus.put(produs.getId(), minus);

        HBox controale = new HBox(14, minus, numar, plus);
        controale.setAlignment(Pos.CENTER);
        card.getChildren().add(controale);
    }

    private void schimbaCantitatea(MeniuItem produs, boolean adauga) {
        if (apelInCurs) return;
        apelInCurs = true;

        Task<ComandaDto> task = new Task<>() {
            @Override
            protected ComandaDto call() throws Exception {
                return adauga
                        ? comandaApi.plus(comandaId, produs.getId())
                        : comandaApi.minus(comandaId, produs.getId());
            }
        };
        task.setOnSucceeded(e -> {
            apelInCurs = false;
            actualizeazaCantitati(task.getValue().toModel());
            actualizeazaControaleCantitate();
        });
        task.setOnFailed(e -> {
            apelInCurs = false;
            arataEroare(task.getException());
        });
        Thread fir = new Thread(task);
        fir.setDaemon(true);
        fir.start();
    }

    private void actualizeazaControaleCantitate() {
        for (Map.Entry<Long, Label> intrare : eticheteCantitate.entrySet()) {
            BigDecimal c = cantitati.getOrDefault(intrare.getKey(), BigDecimal.ZERO);
            intrare.getValue().setText(c.stripTrailingZeros().toPlainString());
            Button minus = butoaneMinus.get(intrare.getKey());
            if (minus != null) {
                minus.setDisable(c.signum() == 0);
            }
        }
    }

    private void incarcaMeniu() {
        meniuApi.loadMeniu()
                .thenAccept(items -> Platform.runLater(() -> {
                    toate.clear();
                    toate.addAll(items);
                    actualizeazaFiltru();
                    aplicaFiltru();
                }))
                .exceptionally(ex -> { arataEroare(ex); return null; });
    }

    private void actualizeazaFiltru() {
        String curent = filtruCategorie.getValue();
        List<String> categorii = new ArrayList<>();
        categorii.add(TOATE_CATEGORIILE);
        categorii.addAll(toate.stream()
                .map(MeniuItem::getCategorie)
                .filter(c -> c != null && !c.isBlank())
                .distinct().sorted().toList());

        filtruCategorie.getItems().setAll(categorii);
        if (curent != null && categorii.contains(curent)) {
            filtruCategorie.setValue(curent);
        } else {
            filtruCategorie.setValue(TOATE_CATEGORIILE);
        }
    }

    private void aplicaFiltru() {
        String cat = filtruCategorie.getValue();
        String text = normalizeaza(cautare.getText());
        boolean toateCategoriile = (cat == null || TOATE_CATEGORIILE.equals(cat));

        produsSelectat = null;
        cardSelectat = null;
        eticheteCantitate.clear();
        butoaneMinus.clear();
        grila.getChildren().setAll(toate.stream()
                .filter(p -> toateCategoriile || cat.equals(p.getCategorie()))
                .filter(p -> text.isEmpty()
                        || normalizeaza(p.getDenumire()).contains(text)
                        || normalizeaza(p.getCategorie()).contains(text)
                        || normalizeaza(p.getDescriere()).contains(text))
                .map(this::creeazaCard)
                .toList());
    }

    // minuscule + fără diacritice, ca "paste" să găsească "Păstrăv"
    private static String normalizeaza(String s) {
        if (s == null) return "";
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }

    private Node creeazaCard(MeniuItem produs) {
        VBox card = MeniuCardRenderer.creeaza(produs, baseUrl);
        if (comandaId != null) {
            adaugaControale(card, produs);
            return card;
        }
        card.setOnMouseClicked(e -> {
            selecteaza(produs, card);
            if (e.getClickCount() == 2) editeaza();
        });
        return card;
    }

    private void selecteaza(MeniuItem produs, Node card) {
        if (cardSelectat != null) cardSelectat.getStyleClass().remove("meniu-card-selected");
        produsSelectat = produs;
        cardSelectat = card;
        card.getStyleClass().add("meniu-card-selected");
    }

    @FXML
    private void adauga() {
        MeniuItem nou = new MeniuItem();
        nou.setCotaTva(new BigDecimal("21.00"));
        nou.setUnitateMasura("buc");
        nou.setDisponibil(true);
        FormularProdusDialog.afiseaza(nou, true, baseUrl)
                .ifPresent(rezultat -> salveazaProdus(rezultat, true));
    }

    @FXML
    private void editeaza() {
        MeniuItem sel = selectat();
        if (sel == null) return;
        FormularProdusDialog.afiseaza(sel, false, baseUrl)
                .ifPresent(rezultat -> salveazaProdus(rezultat, false));
    }

    // Dacă s-a ales o poză, o încarcă întâi; apoi salvează produsul cu numele primit
    private void salveazaProdus(Rezultat rezultat, boolean nou) {
        MeniuItem produs = rezultat.produs();

        CompletableFuture<MeniuItem> pregatit = (rezultat.poza() == null)
                ? CompletableFuture.completedFuture(produs)
                : meniuApi.incarcaImagine(rezultat.poza()).thenApply(nume -> {
            produs.setImagine(nume);
            return produs;
        });

        salveaza(pregatit.thenCompose(p ->
                nou ? meniuApi.adauga(p) : meniuApi.modifica(p.getId(), p)));
    }

    @FXML
    private void comutaDisponibil() {
        MeniuItem sel = selectat();
        if (sel == null) return;
        boolean nou = !Boolean.TRUE.equals(sel.getDisponibil());
        salveaza(meniuApi.seteazaDisponibil(sel.getId(), nou));
    }

    @FXML
    private void sterge() {
        MeniuItem sel = selectat();
        if (sel == null) return;
        Alert confirmare = new Alert(Alert.AlertType.CONFIRMATION,
                "Ștergi produsul „" + sel.getDenumire() + "”?", ButtonType.YES, ButtonType.NO);
        confirmare.showAndWait()
                .filter(b -> b == ButtonType.YES)
                .ifPresent(b -> salveaza(meniuApi.sterge(sel.getId())));
    }

    @FXML
    private void inapoi() {
        if (comandaId != null) {
            if (!apelInCurs) laInapoi.run();
            return;
        }
        try {
            App.setRoot("Dashboard");
        } catch (IOException e) {
            arataEroare(e);
        }
    }

    private MeniuItem selectat() {
        if (produsSelectat == null) {
            new Alert(Alert.AlertType.INFORMATION, "Selectează un produs.").show();
        }
        return produsSelectat;
    }

    private void salveaza(CompletableFuture<?> apel) {
        apel.thenAccept(r -> Platform.runLater(this::incarcaMeniu))
                .exceptionally(ex -> { arataEroare(ex); return null; });
    }

    private void arataEroare(Throwable ex) {
        ex.printStackTrace();
        Platform.runLater(() -> new Alert(Alert.AlertType.ERROR,
                "Operația a eșuat: " + ex.getMessage()).show());
    }
}