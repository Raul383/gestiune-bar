package com.restaurant.model.comanda;

import java.time.LocalDateTime;
import java.util.List;

public class CiornaFactura {

    private final Long id;
    private final Integer numarCiorna;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final List<CiornaFacturaLinie> linii;

    public CiornaFactura(
            Long id,
            Integer numarCiorna,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            List<CiornaFacturaLinie> linii) {

        this.id = id;
        this.numarCiorna = numarCiorna;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.linii = List.copyOf(linii);
    }

    public Long getId() { return id; }
    public Integer getNumarCiorna() { return numarCiorna; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<CiornaFacturaLinie> getLinii() { return linii; }
}