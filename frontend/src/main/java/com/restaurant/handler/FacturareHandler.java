
package com.restaurant.handler;

import com.restaurant.api.CiorneApi;
import com.restaurant.api.ComandaApi;
import com.restaurant.api.FacturiApi;
import com.restaurant.dto.CiornaFacturaRequestDto;
import com.restaurant.model.comanda.CiornaFactura;
import com.restaurant.model.comanda.Comanda;
import com.restaurant.model.comanda.ProdusComanda;

import javafx.collections.ObservableList;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class FacturareHandler {

    private final CiorneApi ciorneApi;
    private final FacturiApi facturiApi;

    public FacturareHandler(
            CiorneApi ciorneApi,
            FacturiApi facturiApi) {

        this.ciorneApi = ciorneApi;
        this.facturiApi = facturiApi;
    }

    public CompletableFuture<Void> finalizeazaComanda(
            Long comandaId,
            List<CiornaFacturaRequestDto> ciorne) {

        return CompletableFuture.runAsync(() -> {
            try {
                ciorneApi.salveazaCiorne(comandaId, ciorne);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).thenCompose(ignorat ->
                facturiApi.finalizeazaComanda(comandaId)
        );
    }

    public void returneazaProduse(
        ObservableList<ProdusComanda> listaComanda,
        ObservableList<ProdusComanda> produseFactura) {

        for (ProdusComanda produs : produseFactura) {

            ProdusComanda produsExistent = null;

            for (ProdusComanda produsComanda : listaComanda) {
                if (produsComanda.getId().equals(produs.getId())) {
                    produsExistent = produsComanda;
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

                int index = listaComanda.indexOf(produsExistent);
                listaComanda.set(index, produsActualizat);

            } else {
                listaComanda.add(produs);
            }
        }
    }

public DateReincarcate reincarcaDateComanda(Long masaId) throws IOException, InterruptedException {
    Comanda comanda = new ComandaApi()
            .getComandaActiva(masaId)
            .toModel();

    List<CiornaFactura> ciorne =
            ciorneApi.getCiorne(comanda.getId());

    return new DateReincarcate(comanda, ciorne);
}

}
