package com.restaurant.app.controller;

import com.restaurant.app.dto.RisipaResponse;
import com.restaurant.app.service.RisipaService;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/risipa")
@RequiredArgsConstructor
public class RisipaController {

    private final RisipaService risipaService;

    @GetMapping
    public List<RisipaResponse> listeaza(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deLa,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate panaLa) {
        return risipaService.listeaza(deLa, panaLa);
    }

    @GetMapping("/{id}")
    public RisipaResponse detalii(@PathVariable Long id) {
        return risipaService.gaseste(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RisipaResponse adauga(@RequestBody RisipaRequest request) {
        return risipaService.adauga(
                request.getInventarId(),
                request.getDataRisipa(),
                request.getCantitate(),
                request.getUnitateMasura(),
                request.getMotiv()
        );
    }

    @PutMapping("/{id}")
    public RisipaResponse modifica(@PathVariable Long id, @RequestBody RisipaRequest request) {
        return risipaService.modifica(
                id,
                request.getInventarId(),
                request.getDataRisipa(),
                request.getCantitate(),
                request.getUnitateMasura(),
                request.getMotiv()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sterge(@PathVariable Long id) {
        risipaService.sterge(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleValidationError(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class RisipaRequest {
        private Long inventarId;
        private LocalDate dataRisipa;
        private BigDecimal cantitate;
        private String unitateMasura;
        private String motiv;
    }
}