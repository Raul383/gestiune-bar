package com.restaurant.controller;

import com.restaurant.api.ObstacoleApi;
import com.restaurant.model.HartaRestaurant;
import com.restaurant.model.Shape;
import com.restaurant.model.Circle;
import com.restaurant.model.Rectangle;

import com.restaurant.dto.ObstacolDto;

import java.util.List;

public class ObstacoleController {

    public int incarcaObstacole(
            List<ObstacolDto> obstacoleDto,
            HartaRestaurant hartaRestaurant) {

        if (obstacoleDto == null || hartaRestaurant == null) {
            return 0;
        }

        int numarAdaugate = 0;

        for (ObstacolDto dto : obstacoleDto) {
            Shape obstacol = creeazaObstacol(dto);

            if (obstacol == null) {
                continue;
            }

            obstacol.setId(dto.id());

            if (hartaRestaurant.addObstacol(obstacol) == 0) {
                numarAdaugate++;
            }
        }

        return numarAdaugate;
    }

    private Shape creeazaObstacol(ObstacolDto dto) {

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
                if (dto.latime() == null || dto.lungime() == null ||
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