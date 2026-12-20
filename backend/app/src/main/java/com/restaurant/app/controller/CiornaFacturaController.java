package com.restaurant.app.controller;

import com.restaurant.app.dto.CiornaFacturaRequest;
import com.restaurant.app.dto.CiornaFacturaResponse;
import com.restaurant.app.service.CiornaFacturaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
@RequestMapping("/api/comenzi/{comandaId}/ciorne")
public class CiornaFacturaController {

    private final CiornaFacturaService ciornaFacturaService;

    public CiornaFacturaController(CiornaFacturaService ciornaFacturaService) {
        this.ciornaFacturaService = ciornaFacturaService;
    }

    @GetMapping
    public List<CiornaFacturaResponse> getCiorne(
            @PathVariable Long comandaId) {

        return ciornaFacturaService.getCiorne(comandaId);
    }

    @PutMapping
    public ResponseEntity<Void> salveazaCiorne(
            @PathVariable Long comandaId,
            @RequestBody List<CiornaFacturaRequest> ciorne) {

        ciornaFacturaService.salveazaCiorne(comandaId, ciorne);

        return ResponseEntity.noContent().build();
    }
}