package com.restaurant.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class ApiClient {
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper mapper;

    public ApiClient() {
        this("http://localhost:8080");
    }

    public ApiClient(String baseUrl) {
        if (baseUrl.endsWith("/")) {
            this.baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        } else {
            this.baseUrl = baseUrl;
        }

        HttpClient.Builder clientBuilder = HttpClient.newBuilder();
        clientBuilder.connectTimeout(Duration.ofSeconds(5));
        this.httpClient = clientBuilder.build();

        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    //filtrarea mare de query uri se face in backend pentru ca sa nu trimita de fiecare data toate inregistratile
    //functie care apeleaza get fara parametrii
    public <T> CompletableFuture<T> GET(String endpoint, TypeReference<T> tipRaspuns) {
        return GET(endpoint, null, tipRaspuns);
    }

    //functie get cu parametri pentru query uri ce necesita filtrate
    public <T> CompletableFuture<T> GET(String endpoint, Map<String, String> parametri, TypeReference<T> tipRaspuns) {

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder();
        requestBuilder.uri(construiesteUri(endpoint, parametri));
        requestBuilder.header("Accept", "application/json");
        requestBuilder.timeout(Duration.ofSeconds(15));
        requestBuilder.GET();
        HttpRequest request = requestBuilder.build();
        afiseazaRequest(request);

        CompletableFuture<HttpResponse<String>> raspuns;
        raspuns = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString());

        return raspuns.thenApply(response -> {
            afiseazaResponse(response);
            return citesteRaspuns(response, tipRaspuns);
        });
    }

    //functie post: trimite un obiect ca JSON in body si citeste raspunsul
    public <T> CompletableFuture<T> POST(String endpoint, Object body, TypeReference<T> tipRaspuns) {

        String json;
        try {
            json = mapper.writeValueAsString(body);
        } catch (JsonProcessingException exception) {
            return CompletableFuture.failedFuture(exception);
        }

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder();
        requestBuilder.uri(construiesteUri(endpoint, null));
        requestBuilder.header("Accept", "application/json");
        requestBuilder.header("Content-Type", "application/json");
        requestBuilder.timeout(Duration.ofSeconds(15));
        requestBuilder.POST(HttpRequest.BodyPublishers.ofString(json));
        HttpRequest request = requestBuilder.build();
        afiseazaRequest(request);

        CompletableFuture<HttpResponse<String>> raspuns;
        raspuns = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString());

        return raspuns.thenApply(response -> {
            afiseazaResponse(response);
            return citesteRaspuns(response, tipRaspuns);
        });
    }

    private <T> T citesteRaspuns(HttpResponse<String> response, TypeReference<T> tipRaspuns) {
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            throw new IllegalStateException("HTTP " + status);
        }

        try {
            return mapper.readValue(response.body(), tipRaspuns);
        } catch (IOException exception) {
            throw new CompletionException(exception);
        }
    }

    private URI construiesteUri(String endpoint, Map<String, String> parametri) {
        String url = baseUrl;
        if (!endpoint.startsWith("/")) {
            url += "/";
        }
        url += endpoint;
        StringJoiner query = new StringJoiner("&");

        if (parametri != null) {
            for (Map.Entry<String, String> parametru : parametri.entrySet()) {
                if (parametru.getValue() != null) {
                    String nume = URLEncoder.encode(parametru.getKey(), StandardCharsets.UTF_8);
                    String valoare = URLEncoder.encode(parametru.getValue(), StandardCharsets.UTF_8);
                    query.add(nume + "=" + valoare);
                }
            }
        }

        if (query.length() > 0) {
            if (endpoint.contains("?")) {
                url += "&";
            } else {
                url += "?";
            }
            url += query.toString();
        }
        return URI.create(url);
    }

    public String getBaseUrl() { return baseUrl; }

    //fctii pt debug tell uri bla bla
    private void afiseazaRequest(HttpRequest request) {
        System.out.println("\n========== REQUEST ==========");

        System.out.println(request.method() + " " + request.uri());

        request.headers().map().forEach((cheie, valori) ->
                System.out.println(cheie + ": " + valori));

        System.out.println("=============================");
    }

    private void afiseazaResponse(HttpResponse<String> response) {
        System.out.println("\n========== RESPONSE =========");

        System.out.println("Protocol: " + response.version());
        System.out.println("Status: " + response.statusCode());

        response.headers().map().forEach((cheie, valori) ->
                System.out.println(cheie + ": " + valori));

        System.out.println("\nBODY:");
        System.out.println(response.body());

        System.out.println("=============================");
    }
}