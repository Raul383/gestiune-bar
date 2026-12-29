package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.dto.ObstacolConfiguratieRequest;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ObstacoleApi {

    private static final String URL = "http://localhost:8080/api/obstacole";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ObstacoleApi() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public List<ObstacolDto> getObstacole() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        verificaRaspuns(response);

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<ObstacolDto>>() {}
        );
    }

    public ObstacolDto creeazaObstacolNou() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL + "/nou"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        verificaRaspuns(response);

        return objectMapper.readValue(response.body(), ObstacolDto.class);
    }

    public void salveazaConfiguratii(
            List<ObstacolConfiguratieRequest> configuratii)
            throws IOException, InterruptedException {

        String json = objectMapper.writeValueAsString(configuratii);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL + "/configuratii"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        verificaRaspuns(response);
    }

    private void verificaRaspuns(HttpResponse<String> response) {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException(
                    "Eroare API (" + response.statusCode() + "): " + response.body());
        }
    }
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ObstacolDto(
            Long id,
            java.math.BigDecimal latime,
            java.math.BigDecimal lungime,
            java.math.BigDecimal raza,
            java.math.BigDecimal coordX,
            java.math.BigDecimal coordY,
            String forma
    ) {}
}