package com.restaurant.app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Obstacole")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Obstacol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(precision = 6, scale = 2)
    private BigDecimal latime;

    @Column(precision = 6, scale = 2)
    private BigDecimal lungime;

    @Column(precision = 6, scale = 2)
    private BigDecimal raza;

    @Column(name = "coord_x", nullable = false, precision = 8, scale = 2)
    private BigDecimal coordX = BigDecimal.ZERO;

    @Column(name = "coord_y", nullable = false, precision = 8, scale = 2)
    private BigDecimal coordY = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String forma = "DREPTUNGHI";

    @Column(nullable = false)
    private Boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false)
    private LocalDateTime updatedAt;
}