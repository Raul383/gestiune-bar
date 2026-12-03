package com.restaurant.app.controller;

import com.restaurant.app.entity.Factura;
import com.restaurant.app.service.FacturiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/facturi")
public class ControllerFacturi {

    private final FacturiService facturiService;

    public ControllerFacturi(FacturiService facturiService) {
        this.facturiService = facturiService;
    }

    // Exemple de apel:
    // GET /api/facturi
    // GET /api/facturi?seria=REST&numar=001&comandaId=10&metodaPlata=ZZZ
    @GetMapping
    public List<Factura> listeazaFacturi(
            @RequestParam(required = false) String seria,
            @RequestParam(required = false) String numar,
            @RequestParam(required = false) Long comandaId,
            @RequestParam(required = false) String metodaPlata) {
        return facturiService.cautaFacturi(seria, numar, comandaId, metodaPlata);
    }

    // GET /api/facturi/{id}
    @GetMapping("/{id}")
    public Factura detaliiFactura(@PathVariable Long id) {
        return facturiService.gasesteDupaId(id);
    }
}