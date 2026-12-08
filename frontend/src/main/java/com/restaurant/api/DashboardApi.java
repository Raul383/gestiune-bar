package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.restaurant.model.dashboard.DateDashboard;

import java.util.concurrent.CompletableFuture;

public class DashboardApi {

    private final ApiClient apiClient;

    public DashboardApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public CompletableFuture<DateDashboard> getDashboard() {
        TypeReference<DateDashboard> tipRaspuns = new TypeReference<DateDashboard>() {};
        return apiClient.GET("/api/dashboard", tipRaspuns);
    }
}
