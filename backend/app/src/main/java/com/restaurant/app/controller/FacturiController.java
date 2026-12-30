package com.restaurant.app.controller;

import com.restaurant.app.service.FacturiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/facturi")
public class FacturiController {

    private final FacturiService facturiService;

    public FacturiController(FacturiService facturiService) {
        this.facturiService = facturiService;
    }

    @PostMapping("/comenzi/{comandaId}/finalizare")
    public ResponseEntity<Void> finalizeazaComanda(
            @PathVariable Long comandaId) {

        facturiService.finalizeazaComanda(comandaId);

        return ResponseEntity.ok().build();
    }
}