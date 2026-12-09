package com.restaurant.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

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
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;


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

    public <T> CompletableFuture<T> GET(String endpoint, TypeReference<T> tipRaspuns) {
        return GET(endpoint, null, tipRaspuns);
    }

    public <T> CompletableFuture<T> GET(String endpoint, Map<String, String> parametri, TypeReference<T> tipRaspuns) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(construiesteUri(endpoint, parametri))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();
        return trimite(request, tipRaspuns);
    }

    public <T> CompletableFuture<T> POST(String endpoint, Object body, TypeReference<T> tipRaspuns) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(construiesteUri(endpoint, null))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(15))
                .POST(HttpRequest.BodyPublishers.ofString(serializeaza(body), StandardCharsets.UTF_8))
                .build();
        return trimite(request, tipRaspuns);
    }

    public <T> CompletableFuture<T> PUT(String endpoint, Object body, TypeReference<T> tipRaspuns) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(construiesteUri(endpoint, null))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(15))
                .PUT(HttpRequest.BodyPublishers.ofString(serializeaza(body), StandardCharsets.UTF_8))
                .build();
        return trimite(request, tipRaspuns);
    }

    public <T> CompletableFuture<T> PATCH(String endpoint, Map<String, String> parametri, TypeReference<T> tipRaspuns) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(construiesteUri(endpoint, parametri))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(15))
                .method("PATCH", HttpRequest.BodyPublishers.noBody())
                .build();
        return trimite(request, tipRaspuns);
    }

    public CompletableFuture<Void> DELETE(String endpoint) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(construiesteUri(endpoint, null))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(15))
                .DELETE()
                .build();
        return trimite(request, null);
    }

    public <T> CompletableFuture<T> UPLOAD(String endpoint, String numeCamp, Path fisier, TypeReference<T> tipRaspuns) {
        byte[] continut;
        try {
            continut = Files.readAllBytes(fisier);
        } catch (IOException e) {
            return CompletableFuture.failedFuture(e);
        }

        String numeFisier = fisier.getFileName().toString().replace("\"", "");
        String tipMime = numeFisier.toLowerCase().endsWith(".png") ? "image/png" : "image/jpeg";
        String boundary = "----Boundary" + UUID.randomUUID();

        ByteArrayOutputStream corp = new ByteArrayOutputStream();
        corp.writeBytes(("--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + numeCamp + "\"; filename=\"" + numeFisier + "\"\r\n"
                + "Content-Type: " + tipMime + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        corp.writeBytes(continut);
        corp.writeBytes(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(construiesteUri(endpoint, null))
                .header("Accept", "application/json")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofByteArray(corp.toByteArray()))
                .build();
        return trimite(request, tipRaspuns);
    }

    private <T> CompletableFuture<T> trimite(HttpRequest request, TypeReference<T> tipRaspuns) {
        afiseazaRequest(request);
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    afiseazaResponse(response);
                    return citesteRaspuns(response, tipRaspuns);
                });
    }

    private String serializeaza(Object body) {
        try {
            return mapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new CompletionException(e);
        }
    }
    private <T> T citesteRaspuns(HttpResponse<String> response, TypeReference<T> tipRaspuns) {
        int status = response.statusCode();
        if (status < 200 || status >= 300) {
            String mesaj = (response.body() != null && !response.body().isBlank())
                    ? response.body()
                    : "HTTP " + status;
            throw new IllegalStateException(mesaj);
        }
        if (tipRaspuns == null || status == 204 || response.body() == null || response.body().isBlank()) {
            return null;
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
            url += (endpoint.contains("?") ? "&" : "?") + query;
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
