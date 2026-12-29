
package com.restaurant.app.controller;

import com.restaurant.app.dto.MasaConfiguratieRequest;
import com.restaurant.app.entity.Masa;
import com.restaurant.app.service.MasaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mese")
public class MasaController {

    private final MasaService masaService;

    public MasaController(MasaService masaService) {
        this.masaService = masaService;
    }

    @GetMapping
    public List<Masa> getMeseActive() {
        return masaService.getMeseActive();
    }

    @PostMapping("/noua")
    public Masa creeazaMasaNoua() {
        return masaService.creeazaMasaNoua();
    }

    @PutMapping("/configuratii")
    public void salveazaConfiguratii(
            @RequestBody List<MasaConfiguratieRequest> configuratii) {
        masaService.salveazaConfiguratii(configuratii);
    }

    @PutMapping("/{id}/nume")
    public void actualizeazaNume(
            @PathVariable Long id,
            @RequestBody NumeMasaRequest request) {

        masaService.actualizeazaNume(id, request.nume());
    }

    public record NumeMasaRequest(String nume) {}
}
