package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.restaurant.model.risipa.RisipaItem;
import com.restaurant.model.risipa.RisipaRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class RisipaApi {
    private final ApiClient client;

    public RisipaApi(ApiClient client) {
        this.client = client;
    }

    public CompletableFuture<List<RisipaItem>> getRisipa(LocalDate deLa, LocalDate panaLa) {
        List<String> params = new ArrayList<>();
        if (deLa != null) {
            params.add("deLa=" + deLa);
        }
        if (panaLa != null) {
            params.add("panaLa=" + panaLa);
        }
        String url = params.isEmpty() ? "/api/risipa" : "/api/risipa?" + String.join("&", params);
        return client.GET(url, new TypeReference<List<RisipaItem>>() {});
    }

    public CompletableFuture<RisipaItem> adauga(RisipaRequest request) {
        return client.POST("/api/risipa", request, new TypeReference<RisipaItem>() {});
    }

    public CompletableFuture<RisipaItem> modifica(Long id, RisipaRequest request) {
        return client.PUT("/api/risipa/" + id, request, new TypeReference<RisipaItem>() {});
    }

    public CompletableFuture<Void> sterge(Long id) {
        return client.DELETE("/api/risipa/" + id);
    }
}