package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.restaurant.model.facturi.Factura;
import com.restaurant.model.facturi.FiltreFacturi;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class FacturiApi {

    private final ApiClient apiClient;

    public FacturiApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public CompletableFuture<List<Factura>> getFacturi(FiltreFacturi filtre) {
        Map<String, String> parametri = new LinkedHashMap<>();

        adaugaParametru(parametri, "seria", filtre.getSeria());
        adaugaParametru(parametri, "numar", filtre.getNumar());
        adaugaParametru(parametri, "client", filtre.getClient());
        adaugaParametru(parametri, "dataDeLa", filtre.getDataDeLa());
        adaugaParametru(parametri, "dataPanaLa", filtre.getDataPanaLa());

        // Tipul rezultatului așteptat din JSON: o listă de obiecte Factura.
        TypeReference<List<Factura>> tipRaspuns = new TypeReference<List<Factura>>() {};
        return apiClient.GET("/api/facturi", parametri, tipRaspuns);
    }

    public CompletableFuture<Factura> getDetaliiFactura(Long id) {
        TypeReference<Factura> tipRaspuns = new TypeReference<Factura>() {};
        return apiClient.GET("/api/facturi/" + id, tipRaspuns);
    }

    // Salvează factura împreună cu produsele sale
    public CompletableFuture<Factura> salveazaFactura(Factura factura) {
        TypeReference<Factura> tipRaspuns = new TypeReference<Factura>() {};

        return apiClient.POST("/api/facturi", factura, tipRaspuns);
    }

    private void adaugaParametru(
            Map<String, String> parametri, String nume, Object valoare) {
        if (valoare != null) {
            parametri.put(nume, valoare.toString());
        }
    }

    public CompletableFuture<Void> finalizeazaComanda(Long comandaId) {
        return apiClient.POST(
                "/api/facturi/comenzi/" + comandaId + "/finalizare",
                null,
                null
        );
    }
}
