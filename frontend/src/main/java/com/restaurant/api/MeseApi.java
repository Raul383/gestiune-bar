package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.dto.MasaConfiguratieRequest;

import com.restaurant.dto.MasaDto;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class MeseApi {

    private static final String URL =
            "http://localhost:8080/api/mese";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public MeseApi() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper()
                .configure(
                        DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                        false
                );
    }

    public List<MasaDto> getMese()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .GET()
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Eroare la preluarea meselor. HTTP: "
                            + response.statusCode()
            );
        }

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<MasaDto>>() {}
        );
    }

    public MasaDto creeazaMasaNoua()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL + "/noua"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200 &&
                response.statusCode() != 201) {
            throw new IOException(
                    "Eroare la crearea mesei. HTTP: "
                            + response.statusCode()
            );
        }

        return objectMapper.readValue(
                response.body(),
                MasaDto.class
        );
    }

    public void salveazaConfiguratii(
            List<MasaConfiguratieRequest> configuratii)
            throws IOException, InterruptedException {

        String json = objectMapper.writeValueAsString(configuratii);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL + "/configuratii"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Eroare la salvarea meselor. HTTP: "
                            + response.statusCode()
            );
        }
    }

    public void actualizeazaNume(Long id, String nume)
            throws IOException, InterruptedException {

        String json = objectMapper.writeValueAsString(
                new NumeMasaRequest(nume)
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL + "/" + id + "/nume"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Eroare la modificarea numelui mesei: " + response.body()
            );
        }
    }

    private record NumeMasaRequest(String nume) {}

}
