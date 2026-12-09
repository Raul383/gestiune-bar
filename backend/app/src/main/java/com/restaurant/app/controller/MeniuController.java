package com.restaurant.app.controller;

import com.restaurant.app.entity.Meniu;
import com.restaurant.app.service.ImagineService;
import com.restaurant.app.service.MeniuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meniu")
@RequiredArgsConstructor
public class MeniuController {

    private final MeniuService meniuService;
    private final ImagineService imagineService;

    @GetMapping
    public List<Meniu> listeaza() {
        return meniuService.listeazaTot();
    }

    @PostMapping
    public Meniu adauga(@RequestBody Meniu produs) {
        return meniuService.adauga(produs);
    }

    @PostMapping(value = "/imagine", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> incarcaImagine(@RequestParam("fisier") MultipartFile fisier) {
        return Map.of("imagine", imagineService.salveaza(fisier));
    }

    @PutMapping("/{id}")
    public Meniu modifica(@PathVariable Long id, @RequestBody Meniu produs) {
        return meniuService.modifica(id, produs);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sterge(@PathVariable Long id) {
        meniuService.sterge(id);
        return ResponseEntity.noContent().build();
    }

    // Erorile de validare din service devin 400, nu 500
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> eroareValidare(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    @PatchMapping("/{id}/disponibil")
    public Meniu seteazaDisponibil(@PathVariable Long id, @RequestParam boolean valoare) {
        return meniuService.seteazaDisponibil(id, valoare);
    }
}