package com.restaurant.app.controller;

import com.restaurant.app.dto.ObstacolConfiguratieRequest;
import com.restaurant.app.entity.Obstacol;
import com.restaurant.app.service.ObstacolService;
import org.springframework.web.bind.annotation.*;
import com.restaurant.app.dto.ObstacolConfiguratieRequest;

import java.util.List;

@RestController
@RequestMapping("/api/obstacole")
public class ObstacolController {

    private final ObstacolService obstacolService;

    public ObstacolController(ObstacolService obstacolService) {
        this.obstacolService = obstacolService;
    }

    @GetMapping
    public List<Obstacol> getObstacoleActive() {
        return obstacolService.getObstacoleActive();
    }

    @PostMapping("/nou")
    public Obstacol creeazaObstacolNou() {
        return obstacolService.creeazaObstacolNou();
    }

    @PutMapping("/configuratii")
    public void salveazaConfiguratii(
            @RequestBody List<ObstacolConfiguratieRequest> configuratii) {
        obstacolService.salveazaConfiguratii(configuratii);
    }
}