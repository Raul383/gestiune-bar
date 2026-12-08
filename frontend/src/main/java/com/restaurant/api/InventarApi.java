package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.restaurant.model.inventar.InventarItem;

import java.math.BigDecimal;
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

        return apiClient.GET("/api/inventar", parametri, new TypeReference<>() {});
    }

    public CompletableFuture<InventarItem> adaugaProdus(InventarItem produs) {
        return apiClient.POST("/api/inventar", produs, new TypeReference<>() {});
    }

    public CompletableFuture<InventarItem> modificaProdus(Long id, InventarItem produs) {
        return apiClient.PUT("/api/inventar/" + id, produs, new TypeReference<>() {});
    }

    public CompletableFuture<InventarItem> aprovizioneaza(Long id, BigDecimal cantitate, BigDecimal pretAchizitie) {
        Map<String, String> parametri = new LinkedHashMap<>();
        parametri.put("cantitate", cantitate.toPlainString());
        if (pretAchizitie != null) {
            parametri.put("pretAchizitie", pretAchizitie.toPlainString());
        }
        return apiClient.PATCH("/api/inventar/" + id + "/aprovizionare", parametri, new TypeReference<>() {});
    }

    public CompletableFuture<Void> stergeProdus(Long id) {
        return apiClient.DELETE("/api/inventar/" + id);
    }
}
