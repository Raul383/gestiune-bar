package com.restaurant.renderer;

import com.restaurant.model.meniu.MeniuItem;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

public final class MeniuCardRenderer {
    private static final double LATIME = 200;
    private static final double INALTIME_POZA = 140;

    private MeniuCardRenderer() {}

    public static VBox creeaza(MeniuItem item, String baseUrl) {
        ImageView poza = new ImageView();
        poza.setFitWidth(LATIME);
        poza.setFitHeight(INALTIME_POZA);
        poza.setPreserveRatio(true);
        poza.setImage(incarcaPoza(baseUrl, item.getImagine()));

        StackPane cadru = new StackPane(poza);
        cadru.getStyleClass().add("meniu-image-frame");
        cadru.setMinSize(LATIME, INALTIME_POZA);
        cadru.setPrefSize(LATIME, INALTIME_POZA);
        cadru.setMaxSize(LATIME, INALTIME_POZA);
        Rectangle colturi = new Rectangle(LATIME, INALTIME_POZA);
        colturi.setArcWidth(20);
        colturi.setArcHeight(20);
        cadru.setClip(colturi);

        boolean indisponibil = Boolean.FALSE.equals(item.getDisponibil());
        if (indisponibil) {
            Label badge = new Label("Indisponibil");
            badge.getStyleClass().add("meniu-badge-indisponibil");
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            StackPane.setMargin(badge, new Insets(8));
            cadru.getChildren().add(badge);
        }

        Label denumire = new Label(item.getDenumire());
        denumire.getStyleClass().add("meniu-card-title");
        denumire.setWrapText(true);
        denumire.setMaxWidth(LATIME);

        Label categorie = new Label(item.getCategorie() == null ? "" : item.getCategorie());
        categorie.getStyleClass().add("meniu-card-category");

        Label pret = new Label(item.getPret() + " lei");
        pret.getStyleClass().add("meniu-card-price");

        VBox card = new VBox(6, cadru, denumire, categorie, pret);
        card.getStyleClass().add("meniu-card");
        card.setPrefWidth(LATIME + 28);   // + padding și bordură
        card.setMaxWidth(LATIME + 28);
        card.setOpacity(indisponibil ? 0.6 : 1.0);
        return card;
    }

    private static Image incarcaPoza(String baseUrl, String numeFisier) {
        if (numeFisier == null || numeFisier.isBlank()) return null;
        return new Image(baseUrl + "/images/meniu/" + numeFisier, LATIME, INALTIME_POZA, true, true, true);
    }
}