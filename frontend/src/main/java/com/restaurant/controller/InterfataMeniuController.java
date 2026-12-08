package com.restaurant.controller;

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
    private MeniuApi meniuApi;
    private String baseUrl;
    @FXML private TextField cautare;

    private MeniuItem produsSelectat;
    private Node cardSelectat;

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
        List<String> categorii = toate.stream()
                .map(MeniuItem::getCategorie)
                .filter(c -> c != null && !c.isBlank())
                .distinct().sorted().toList();
        filtruCategorie.getItems().setAll(categorii);
        filtruCategorie.setValue(categorii.contains(curent) ? curent : null);
    }

    private void aplicaFiltru() {
        String cat = filtruCategorie.getValue();
        String text = normalizeaza(cautare.getText());

        produsSelectat = null;
        cardSelectat = null;
        grila.getChildren().setAll(toate.stream()
                .filter(p -> cat == null || cat.equals(p.getCategorie()))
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
        Node card = MeniuCardRenderer.creeaza(produs, baseUrl);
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