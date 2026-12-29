
package com.restaurant.app.controller;

import com.restaurant.app.service.ComandaProduseService;
import com.restaurant.app.dto.ComandaResponse;
import com.restaurant.app.service.ComandaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/comenzi")
public class ComandaController {

    private final ComandaService comandaService;
    private final ComandaProduseService produseService;

    public ComandaController(ComandaService comandaService,
                             ComandaProduseService produseService) {
        this.comandaService = comandaService;
        this.produseService = produseService;
    }

    @PostMapping("/masa/{masaId}")
    public ComandaResponse deschideComanda(@PathVariable Long masaId) {
        return produseService.deschide(masaId);
    }

    @PostMapping("/{id}/produse/{meniuId}/plus")
    public ComandaResponse plus(@PathVariable Long id, @PathVariable Long meniuId) {
        return produseService.plus(id, meniuId);
    }

    @PostMapping("/{id}/produse/{meniuId}/minus")
    public ComandaResponse minus(@PathVariable Long id, @PathVariable Long meniuId) {
        return produseService.minus(id, meniuId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComandaResponse> getComandaById(
            @PathVariable Long id) {

        try {
            ComandaResponse comanda =
                    comandaService.getComandaById(id);

            return ResponseEntity.ok(comanda);

        } catch (RuntimeException e) {
            if (e.getMessage() != null
                    && e.getMessage().startsWith("Comanda cu ID-ul")) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, e.getMessage()
                );
            }
            throw e;
        }
    }

    @GetMapping("/masa/{masaId}")
    public ComandaResponse getComandaActivaByMasaId(
            @PathVariable Long masaId) {

        return comandaService.getComandaActivaByMasaId(masaId);
    }

    @GetMapping("/masa/{masaId}/activa")
    public boolean areComandaActiva(@PathVariable Long masaId) {
        return comandaService.areComandaActiva(masaId);
    }

    @GetMapping("/mese-active")
    public List<Long> getMeseCuComenziActive() {
        return comandaService.getIdMeseCuComenziActive();
    }
}