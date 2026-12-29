
package com.restaurant.app.controller;

import com.restaurant.app.entity.ConfiguratieRestaurant;
import com.restaurant.app.service.ConfiguratieRestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/configuratie-restaurant")
@RequiredArgsConstructor
public class ConfiguratieRestaurantController {

    private final ConfiguratieRestaurantService service;

    @GetMapping
    public ConfiguratieRestaurant getConfiguratie() {
        return service.getConfiguratie();
    }

    @PutMapping
    public ConfiguratieRestaurant actualizeazaConfiguratie(
            @RequestBody ConfiguratieRequest request) {

        return service.actualizeazaConfiguratie(
                request.lungime(),
                request.inaltime()
        );
    }

    public record ConfiguratieRequest(
            BigDecimal lungime,
            BigDecimal inaltime
    ) {}
}
