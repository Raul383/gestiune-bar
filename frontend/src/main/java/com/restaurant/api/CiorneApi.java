package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.restaurant.dto.CiornaFacturaDto;
import com.restaurant.dto.CiornaFacturaRequestDto;
import com.restaurant.model.comanda.CiornaFactura;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class CiorneApi {

    private static final String URL =
        "http://localhost:8080/api/comenzi/";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public CiorneApi() {
        this.httpClient = HttpClient.newHttpClient();

        this.objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(
                DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                false
            );
    }

    public List<CiornaFactura> getCiorne(Long comandaId)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(URL + comandaId + "/ciorne"))
            .GET()
            .build();

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                "Eroare la preluarea ciornelor. HTTP: "
                + response.statusCode()
            );
        }

        List<CiornaFacturaDto> dtoList = objectMapper.readValue(
            response.body(),
            new TypeReference<List<CiornaFacturaDto>>() {}
        );

        return dtoList.stream()
            .map(CiornaFacturaDto::toModel)
            .toList();
    }

    public void salveazaCiorne(
            Long comandaId,
            List<CiornaFacturaRequestDto> ciorne
    ) throws IOException, InterruptedException {

        String json = objectMapper.writeValueAsString(ciorne);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL + comandaId + "/ciorne"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 204) {
            throw new IOException(
                    "Eroare la salvarea ciornelor. HTTP "
                    + response.statusCode()
                    + ": " + response.body()
            );
        }
    }
}