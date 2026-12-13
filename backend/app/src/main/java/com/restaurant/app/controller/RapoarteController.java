package com.restaurant.app.controller;

import com.restaurant.app.dto.rapoarte.DateRaport;
import com.restaurant.app.service.RapoarteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/rapoarte")
public class RapoarteController {

    private final RapoarteService rapoarteService;

    public RapoarteController(RapoarteService rapoarteService) {
        this.rapoarteService = rapoarteService;
    }

    @GetMapping
    public DateRaport getRaport(
            @RequestParam("tip") String tip,
            @RequestParam("dataDeLa") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataDeLa,
            @RequestParam("dataPanaLa") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataPanaLa) {
        return rapoarteService.getRaport(tip, dataDeLa, dataPanaLa);
    }
}
