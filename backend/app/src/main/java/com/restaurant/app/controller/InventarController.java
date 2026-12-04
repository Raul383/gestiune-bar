package com.restaurant.app.controller;

import com.restaurant.app.entity.Inventar;
import com.restaurant.app.service.InventarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/inventar")
@RequiredArgsConstructor
public class InventarController {

    private final InventarService inventarService;

    // GET /api/inventar
    // GET /api/inventar?denumire=bere&doarStocCritic=true
    @GetMapping
    public List<Inventar> listeazaInventar(
            @RequestParam(required = false) String denumire,
            @RequestParam(required = false) Boolean doarStocCritic) {
        return inventarService.cautaInventar(denumire, doarStocCritic);
    }

    // GET /api/inventar/{id}
    @GetMapping("/{id}")
    public Inventar detalii(@PathVariable Long id) {
        return inventarService.gaseste(id);
    }

    // POST /api/inventar
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Inventar adauga(@RequestBody Inventar produs) {
        return inventarService.adauga(produs);
    }

    // PUT /api/inventar/{id}
    @PutMapping("/{id}")
    public Inventar modifica(@PathVariable Long id, @RequestBody Inventar produs) {
        return inventarService.modifica(id, produs);
    }

    // PATCH /api/inventar/{id}/aprovizionare?cantitate=10.5&pretAchizitie=6.20
    @PatchMapping("/{id}/aprovizionare")
    public Inventar aprovizioneaza(
            @PathVariable Long id,
            @RequestParam BigDecimal cantitate,
            @RequestParam(required = false) BigDecimal pretAchizitie) {
        return inventarService.aprovizioneaza(id, cantitate, pretAchizitie);
    }

    // DELETE /api/inventar/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Long id) {
        inventarService.sterge(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleValidationError(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}