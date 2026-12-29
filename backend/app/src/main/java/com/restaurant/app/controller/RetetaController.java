package com.restaurant.app.controller;

import com.restaurant.app.dto.RetetaResponse;
import com.restaurant.app.service.RetetaService;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/retete")
@RequiredArgsConstructor
public class RetetaController {

    private final RetetaService retetaService;

    @GetMapping
    public List<RetetaResponse> listeaza(@RequestParam(required = false) Long meniuId) {
        return retetaService.listeaza(meniuId);
    }

    @GetMapping("/{id}")
    public RetetaResponse detalii(@PathVariable Long id) {
        return retetaService.gaseste(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RetetaResponse adauga(@RequestBody RetetaRequest request) {
        return retetaService.adauga(request.getMeniuId(), request.getInventarId(), request.getCantitate(),
                request.getUnitateMasura(), request.getObservatii());
    }

    @PutMapping("/{id}")
    public RetetaResponse modifica(@PathVariable Long id, @RequestBody RetetaRequest request) {
        return retetaService.modifica(id, request.getMeniuId(), request.getInventarId(), request.getCantitate(),
                request.getUnitateMasura(), request.getObservatii());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Long id) {
        retetaService.sterge(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleValidationError(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class RetetaRequest {
        private Long meniuId;
        private Long inventarId;
        private BigDecimal cantitate;
        private String unitateMasura;
        private String observatii;
    }
}