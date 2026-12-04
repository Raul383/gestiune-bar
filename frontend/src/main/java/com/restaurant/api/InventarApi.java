package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.restaurant.model.inventar.InventarItem;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class InventarApi {

    private final ApiClient apiClient;

    public InventarApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public CompletableFuture<List<InventarItem>> getInventar(String denumire, boolean doarStocCritic) {
        Map<String, String> parametri = new LinkedHashMap<>();

        if (denumire != null && !denumire.isBlank()) {
            parametri.put("denumire", denumire.trim());
        }
        if (doarStocCritic) {
            parametri.put("doarStocCritic", "true");
        }

        TypeReference<List<InventarItem>> tipRaspuns = new TypeReference<List<InventarItem>>() {};
        return apiClient.GET("/api/inventar", parametri, tipRaspuns);
    }
}