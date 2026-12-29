
package com.restaurant.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import com.restaurant.dto.ComandaDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class ComandaApi {

    private static final String URL =
            "http://localhost:8080/api/comenzi/masa/";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ComandaApi() {
        this.httpClient = HttpClient.newHttpClient();

        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);
    }

    private static final String URL_COMENZI = "http://localhost:8080/api/comenzi/";

    public ComandaDto deschideComanda(Long masaId)
            throws IOException, InterruptedException {
        return trimitePost(URL_COMENZI + "masa/" + masaId);
    }

    public ComandaDto plus(Long comandaId, Long meniuId)
            throws IOException, InterruptedException {
        return trimitePost(URL_COMENZI + comandaId + "/produse/" + meniuId + "/plus");
    }

    public ComandaDto minus(Long comandaId, Long meniuId)
            throws IOException, InterruptedException {
        return trimitePost(URL_COMENZI + comandaId + "/produse/" + meniuId + "/minus");
    }

    private ComandaDto trimitePost(String url)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            String mesaj = objectMapper.readTree(response.body())
                    .path("message").asText("");
            throw new IOException(mesaj.isBlank()
                    ? "HTTP " + response.statusCode() : mesaj);
        }
        return objectMapper.readValue(response.body(), ComandaDto.class);
    }

    public ComandaDto getComandaActiva(Long masaId)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL + masaId))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Eroare la preluarea comenzii. HTTP: "
                            + response.statusCode()
            );
        }

        String json = response.body();

        // Nu există comandă activă
        if (json == null || json.isBlank() || json.equals("null")) {
            return null;
        }

        return objectMapper.readValue(json, ComandaDto.class);
    }

    public List<Long> getMeseCuComenziActive()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_COMENZI + "mese-active"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
                throw new IOException(
                        "Nu s-au putut încărca mesele cu comenzi active."
                );
        }

        return objectMapper.readValue(
                response.body(),
                new TypeReference<List<Long>>() {}
        );
    }
}
