package com.restaurant.handler;

import com.restaurant.model.comanda.ProdusComanda;

import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.event.ActionEvent;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.Optional;

public class MutarePartialaStrategy implements MutareProdusStrategy {

    @Override
    public void muta(
            ListView<ProdusComanda> sursa,
            ListView<ProdusComanda> destinatie,
            ProdusComanda produs) {

        Optional<BigDecimal> cantitate = cereCantitate(produs);

        if (cantitate.isEmpty()) {
            return;
        }

        BigDecimal cantitateMutata = cantitate.get();
        BigDecimal cantitateTotala = produs.getCantitate();

        int index = sursa.getItems().indexOf(produs);

        if (cantitateMutata.compareTo(cantitateTotala) == 0) {

            sursa.getItems().remove(produs);
            adaugaSauStackeaza(destinatie, produs);

        } else {

            BigDecimal cantitateRamasa =
                    cantitateTotala.subtract(cantitateMutata);

            ProdusComanda produsRamas = new ProdusComanda(
                    produs.getId(),
                    produs.getNume(),
                    produs.getPretUnitar(),
                    cantitateRamasa
            );

            ProdusComanda produsMutat = new ProdusComanda(
                    produs.getId(),
                    produs.getNume(),
                    produs.getPretUnitar(),
                    cantitateMutata
            );

            sursa.getItems().set(index, produsRamas);
            adaugaSauStackeaza(destinatie, produsMutat);
        }
    }

    private void adaugaSauStackeaza(
            ListView<ProdusComanda> lista,
            ProdusComanda produs) {

        ProdusComanda produsExistent = null;

        for (ProdusComanda produsDinLista : lista.getItems()) {
            if (produsDinLista.getId().equals(produs.getId())) {
                produsExistent = produsDinLista;
                break;
            }
        }

        if (produsExistent != null) {

            BigDecimal cantitateNoua =
                    produsExistent.getCantitate().add(produs.getCantitate());

            ProdusComanda produsActualizat = new ProdusComanda(
                    produsExistent.getId(),
                    produsExistent.getNume(),
                    produsExistent.getPretUnitar(),
                    cantitateNoua
            );

            int index = lista.getItems().indexOf(produsExistent);
            lista.getItems().set(index, produsActualizat);

        } else {
            lista.getItems().add(produs);
        }
    }

    private Optional<BigDecimal> cereCantitate(ProdusComanda produs) {

        BigDecimal cantitateTotala = produs.getCantitate();

        Spinner<Double> spinner = new Spinner<>();

        SpinnerValueFactory.DoubleSpinnerValueFactory valueFactory =
                new SpinnerValueFactory.DoubleSpinnerValueFactory(
                        0,
                        cantitateTotala.doubleValue(),
                        cantitateTotala.doubleValue(),
                        1
                );

        spinner.setValueFactory(valueFactory);
        spinner.setEditable(true);

        Dialog<BigDecimal> dialog = new Dialog<>();

        dialog.setTitle("Mutare produs");
        dialog.setHeaderText(
                "Ce cantitate dorești să muți din " + produs.getNume() + "?"
        );

        VBox continut = new VBox(10);

        continut.getChildren().addAll(
                new Label("Cantitate disponibilă: " + cantitateTotala),
                spinner
        );

        dialog.getDialogPane().setContent(continut);

        ButtonType butonOK = new ButtonType(
                "Mută",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                butonOK,
                ButtonType.CANCEL
        );

        dialog.getDialogPane()
                .lookupButton(butonOK)
                .addEventFilter(
                        ActionEvent.ACTION,
                        event -> {
                            try {
                                String text = spinner.getEditor().getText().trim();

                                double valoare = Double.parseDouble(
                                        text.replace(',', '.')
                                );

                                if (!Double.isFinite(valoare)
                                        || valoare <= 0
                                        || valoare > cantitateTotala.doubleValue()) {
                                    event.consume();
                                } else {
                                    spinner.getValueFactory().setValue(valoare);
                                }

                            } catch (NumberFormatException e) {
                                event.consume();
                            }
                        }
                );

        dialog.setResultConverter(buton -> {
            if (buton == butonOK) {
                return BigDecimal.valueOf(spinner.getValue());
            }

            return null;
        });

        return dialog.showAndWait();
    }
}