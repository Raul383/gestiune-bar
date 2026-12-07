package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.restaurant.model.meniu.MeniuItem;

import java.util.List;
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
}