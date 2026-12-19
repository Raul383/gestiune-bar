
package com.restaurant.app.controller;

import com.restaurant.app.dto.ComandaResponse;
import com.restaurant.app.service.ComandaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/comenzi")
public class ComandaController {

    private final ComandaService comandaService;

    public ComandaController(ComandaService comandaService) {
        this.comandaService = comandaService;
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

}