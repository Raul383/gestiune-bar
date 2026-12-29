package com.restaurant.app.service;

import com.restaurant.app.entity.ConfiguratieRestaurant;
import com.restaurant.app.repository.ConfiguratieRestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ConfiguratieRestaurantService {

    private static final Long CONFIGURATIE_ID = 1L;

    private final ConfiguratieRestaurantRepository repository;

    public ConfiguratieRestaurant getConfiguratie() {
        return repository.findById(CONFIGURATIE_ID)
                .orElseThrow(() -> new RuntimeException(
                        "Configurația restaurantului nu există."
                ));
    }

    @Transactional
    public ConfiguratieRestaurant actualizeazaConfiguratie(
            BigDecimal lungime,
            BigDecimal inaltime) {

        ConfiguratieRestaurant configuratie = getConfiguratie();

        configuratie.setLungime(lungime);
        configuratie.setInaltime(inaltime);

        return repository.save(configuratie);
    }
}
