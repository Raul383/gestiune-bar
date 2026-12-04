package com.restaurant.app.controller;

import com.restaurant.app.entity.Factura;
import com.restaurant.app.service.FacturiService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/facturi")z
public class ControllerFacturi {

    private final FacturiService facturiService;

    public ControllerFacturi(FacturiService facturiService) {
        this.facturiService = facturiService;
    }

    // Exemple de apel:
    // GET /api/facturi
    // GET /api/facturi?client=Popescu&dataDeLa=2026-12-01&dataPanaLa=2026-12-31
    @GetMapping
    public List<Factura> listeazaFacturi(
            @RequestParam(required = false) String seria,
            @RequestParam(required = false) String numar,
            @RequestParam(required = false) String client,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataDeLa,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataPanaLa) {
        return facturiService.cautaFacturi(seria, numar, client, dataDeLa, dataPanaLa);
    }

    // GET /api/facturi/{id}
    @GetMapping("/{id}")
    public Factura detaliiFactura(@PathVariable Long id) {
        return facturiService.gasesteDupaId(id);
    }
}
