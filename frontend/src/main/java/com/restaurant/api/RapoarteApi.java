package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.restaurant.model.rapoarte.DateRaport;
import com.restaurant.model.rapoarte.TipRaport;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class RapoarteApi {
    private final ApiClient apiClient;

    public RapoarteApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public CompletableFuture<DateRaport> getRaport(TipRaport tip, LocalDate dataDeLa, LocalDate dataPanaLa) {
        Map<String, String> parametri = new LinkedHashMap<>();
        parametri.put("tip", tip.name());
        parametri.put("dataDeLa", dataDeLa.toString());
        parametri.put("dataPanaLa", dataPanaLa.toString());
        TypeReference<DateRaport> tipRaspuns = new TypeReference<DateRaport>() {};
        return apiClient.GET("/api/rapoarte", parametri, tipRaspuns);
    }
}
