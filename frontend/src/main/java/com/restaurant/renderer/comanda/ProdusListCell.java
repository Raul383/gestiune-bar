package com.restaurant.renderer.comanda;

import java.math.RoundingMode;

import com.restaurant.model.comanda.ProdusComanda;

import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class ProdusListCell extends ListCell<ProdusComanda> {

    private final Label labelNume = new Label();
    private final Label labelCantitate = new Label();
    private final Label labelPret = new Label();

    private final Region spacer = new Region();
    private final HBox container = new HBox(10);

    public ProdusListCell() {
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        container.getChildren().addAll(
                labelNume,
                labelCantitate,
                spacer,
                labelPret
        );
        container.setStyle("-fx-padding: 8;");
    }

    @Override
    protected void updateItem(ProdusComanda produs, boolean empty) {
        super.updateItem(produs, empty);

        if (empty || produs == null) {
            setGraphic(null);
            setText(null);
        } else {
            labelNume.setText(produs.getNume());
            
            labelCantitate.setText(
                    "x " + produs.getCantitate().stripTrailingZeros().toPlainString()
            );

            labelPret.setText(
                    produs.getPretUnitar()
                            .setScale(2, RoundingMode.HALF_UP)
                            .toPlainString() + " lei"
            );

            setGraphic(container);
        }
    }
}