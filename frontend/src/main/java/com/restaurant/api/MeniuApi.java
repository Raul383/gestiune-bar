package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.restaurant.model.meniu.MeniuItem;
import java.nio.file.Path;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class MeniuApi {
    private final ApiClient client;

    public MeniuApi(ApiClient client) {
        this.client = client;
    }

    public CompletableFuture<List<MeniuItem>> loadMeniu() {
        return client.GET("/api/meniu", new TypeReference<List<MeniuItem>>() {});
    }

    public CompletableFuture<MeniuItem> adauga(MeniuItem produs) {
        return client.POST("/api/meniu", produs, new TypeReference<MeniuItem>() {});
    }

    public CompletableFuture<MeniuItem> modifica(Long id, MeniuItem produs) {
        return client.PUT("/api/meniu/" + id, produs, new TypeReference<MeniuItem>() {});
    }

    public CompletableFuture<Void> sterge(Long id) {
        return client.DELETE("/api/meniu/" + id);
    }

    public CompletableFuture<MeniuItem> seteazaDisponibil(Long id, boolean disponibil) {
        return client.PATCH("/api/meniu/" + id + "/disponibil",
                Map.of("valoare", String.valueOf(disponibil)),
                new TypeReference<MeniuItem>() {});
    }

    public CompletableFuture<String> incarcaImagine(Path fisier) {
        return client.UPLOAD("/api/meniu/imagine", "fisier", fisier,
                        new TypeReference<Map<String, String>>() {})
                .thenApply(raspuns -> raspuns.get("imagine"));
    }
}