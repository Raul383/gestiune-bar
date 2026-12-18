
package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.fasterxml.jackson.databind.DeserializationFeature;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class MeseApi {

    private static final String URL = "http://localhost:8080/api/mese";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public MeseApi() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);
    }

    public List<MasaDto> getMese() throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .GET()
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );
        System.out.println("========== API MESE ==========");
        System.out.println("Status HTTP: " + response.statusCode());
        System.out.println("JSON primit:");
        System.out.println(response.body());
        System.out.println("==============================");

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Eroare la preluarea meselor. Cod HTTP: "
                            + response.statusCode()
            );
        }

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<MasaDto>>() {}
        );
    }

    public record MasaDto(
        Long id,
        String nume,
        BigDecimal latime,
        BigDecimal lungime,
        BigDecimal raza,
        BigDecimal coordX,
        BigDecimal coordY,
        String forma,
        boolean ocupata
    ) {}
}
