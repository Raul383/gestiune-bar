
package com.restaurant.app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "Ciorne_Factura_Linii")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CiornaFacturaLinie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ciorna_factura_id", nullable = false)
    private CiornaFactura ciornaFactura;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comanda_linie_id", nullable = false)
    private ComandaLinie comandaLinie;

    @Column(name = "denumire_produs", nullable = false, length = 255)
    private String denumireProdus;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal cantitate;

    @Column(name = "pret_unitar", nullable = false, precision = 15, scale = 2)
    private BigDecimal pretUnitar;

    @Column(name = "cota_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal cotaTva;
}
