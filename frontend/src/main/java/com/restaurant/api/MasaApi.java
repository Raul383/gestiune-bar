
package com.restaurant.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.restaurant.dto.MasaConfiguratieRequest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class MasaApi {

    private static final String URL =
            "http://localhost:8080/api/mese/noua";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public MasaApi() {
        this.httpClient = HttpClient.newHttpClient();

        this.objectMapper = new ObjectMapper()
                .configure(
                    DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                    false
                );
    }

    public MeseApi.MasaDto creeazaMasaNoua()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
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
                MeseApi.MasaDto.class
        );
    }

    public void salveazaConfiguratii(List<MasaConfiguratieRequest> configuratii)
        throws IOException, InterruptedException {

        String json = objectMapper.writeValueAsString(configuratii);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/api/mese/configuratii"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Eroare la salvarea meselor. HTTP: " + response.statusCode()
            );
        }
    }
}
