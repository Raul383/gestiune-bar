
package com.restaurant.controller;

import com.restaurant.api.MeseApi;
import com.restaurant.model.HartaRestaurant;
import com.restaurant.model.Shape;
import com.restaurant.model.Circle;
import com.restaurant.model.Rectangle;
import com.restaurant.model.Point;
import com.restaurant.dto.MasaDto;

import java.util.List;

public class MeseController {

    public int incarcaMese(
            List<MasaDto> meseDto,
            HartaRestaurant hartaRestaurant) {

        if (meseDto == null || hartaRestaurant == null) {
            return 0;
        }

        int numarMeseAdaugate = 0;

        for (MasaDto dto : meseDto) {

            Shape masa = creeazaMasa(dto);

            if (masa == null) {
                System.out.println(
                        "Forma invalida pentru masa: " + dto.nume()
                );
                continue;
            }

            masa.setId(dto.id());
            masa.setNume(dto.nume());

            if (hartaRestaurant.addMasa(masa) == 0) {
                numarMeseAdaugate++;
            } else {
                System.out.println(
                        "Masa nu a putut fi adaugata: " + dto.nume()
                );
            }
        }

        return numarMeseAdaugate;
    }

    private Shape creeazaMasa(MasaDto dto) {

        if (dto.forma() == null ||
                dto.coordX() == null ||
                dto.coordY() == null) {
            return null;
        }

        switch (dto.forma().toUpperCase()) {

            case "CERC" -> {
                if (dto.raza() == null || dto.raza().signum() <= 0) {
                    return null;
                }

                return new Circle(
                        dto.coordX().doubleValue(),
                        dto.coordY().doubleValue(),
                        dto.raza().doubleValue()
                );
            }

            case "DREPTUNGHI" -> {
                if (dto.latime() == null ||
                        dto.lungime() == null ||
                        dto.latime().signum() <= 0 ||
                        dto.lungime().signum() <= 0) {
                    return null;
                }

                double x = dto.coordX().doubleValue();
                double y = dto.coordY().doubleValue();

                return new Rectangle(
                        x, y,
                        x + dto.latime().doubleValue(),
                        y + dto.lungime().doubleValue()
                );
            }

            default -> {
                return null;
            }
        }
    }
}
