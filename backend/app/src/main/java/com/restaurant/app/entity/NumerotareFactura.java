package com.restaurant.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "NumerotareFacturi")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NumerotareFactura {

    @Id
    private String seria;

    @Column(name = "ultimul_numar", nullable = false)
    private Long ultimulNumar;
}