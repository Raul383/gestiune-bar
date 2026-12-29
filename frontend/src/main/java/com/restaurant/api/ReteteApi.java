package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.restaurant.model.retete.RetetaItem;
import com.restaurant.model.retete.RetetaRequest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ReteteApi {

    private final ApiClient apiClient;

    public ReteteApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public CompletableFuture<List<RetetaItem>> getRetete(Long meniuId) {
        Map<String, String> parametri = new LinkedHashMap<>();
        if (meniuId != null) {
            parametri.put("meniuId", meniuId.toString());
        }
        return apiClient.GET("/api/retete", parametri, new TypeReference<>() {});
    }

    public CompletableFuture<RetetaItem> adaugaIngredient(RetetaRequest request) {
        return apiClient.POST("/api/retete", request, new TypeReference<>() {});
    }

    public CompletableFuture<RetetaItem> modificaIngredient(Long id, RetetaRequest request) {
        return apiClient.PUT("/api/retete/" + id, request, new TypeReference<>() {});
    }

    public CompletableFuture<Void> stergeIngredient(Long id) {
        return apiClient.DELETE("/api/retete/" + id);
    }
}