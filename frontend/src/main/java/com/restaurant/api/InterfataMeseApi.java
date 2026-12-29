package com.restaurant.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.restaurant.model.HartaRestaurant;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.restaurant.dto.ConfiguratieDto;

public class InterfataMeseApi {

    private static final String URL_CONFIGURATIE =
            "http://localhost:8080/api/configuratie-restaurant";

    private static final String URL_COMENZI =
            "http://localhost:8080/api/comenzi";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private final ObjectMapper objectMapper = new ObjectMapper()
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    // Temporar, până conectăm încărcarea configurației din backend.
    public HartaRestaurant loadRestaurant() throws IOException, InterruptedException {
        //return new HartaRestaurant(8, 12);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_CONFIGURATIE))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Nu s-a putut încărca configurația restaurantului."
            );
        }

        ConfiguratieDto configuratie = objectMapper.readValue(
                response.body(),
                ConfiguratieDto.class
        );

        return new HartaRestaurant(
                configuratie.lungime().doubleValue(),
                configuratie.inaltime().doubleValue()
        );
    
    }

    public boolean areComandaActiva(Long masaId)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_COMENZI + "/masa/" + masaId + "/activa"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException("Nu s-a putut verifica comanda mesei.");
        }

        return Boolean.parseBoolean(response.body());
    }

    public void salveazaConfiguratie(double lungime, double inaltime)
            throws IOException, InterruptedException {

        String json = """
                {
                    "lungime": %s,
                    "inaltime": %s
                }
                """.formatted(
                BigDecimal.valueOf(lungime).toPlainString(),
                BigDecimal.valueOf(inaltime).toPlainString()
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL_CONFIGURATIE))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Nu s-a putut salva configurația restaurantului: "
                            + response.body()
            );
        }
    }
}