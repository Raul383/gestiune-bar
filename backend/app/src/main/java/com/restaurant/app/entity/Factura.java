package com.restaurant.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(
    name = "Facturi",
    uniqueConstraints = @UniqueConstraint(name = "uk_factura_serie_numar", columnNames = {"seria", "numar"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comanda_id")
    @JsonIgnore
    private Comanda comanda;

    // ID-ul este trimis în JSON fără încărcarea întregii comenzi.
    @Column(name = "comanda_id", insertable = false, updatable = false)
    private Long comandaId;

    @Column(nullable = false, length = 4, columnDefinition = "CHAR(4)")
    private String seria = "REST";

    @Column(nullable = false, length = 30)
    private String numar;

    @CreationTimestamp
    @Column(name = "data_emiterii", updatable = false)
    private LocalDateTime dataEmiterii;

    @Column(name = "data_prestarii")
    private LocalDateTime dataPrestarii;

    @Column(name = "vanzator_cui", length = 15)
    private String vanzatorCui;

    @Column(name = "cumparator_cnp", length = 13)
    private String cumparatorCnp = "0000000000000";

    @Column(name = "metoda_plata", nullable = false, columnDefinition = "ENUM('10','30','42','48','68','ZZZ')")
    private String metodaPlata = "ZZZ";

    @Column(name = "vanzator_denumire", nullable = false, length = 255)
    private String vanzatorDenumire;

    @Column(name = "vanzator_adresa", nullable = false, columnDefinition = "TEXT")
    private String vanzatorAdresa;

    @Column(name = "cumparator_denumire", nullable = false, length = 255)
    private String cumparatorDenumire = "Client Restaurant";

    @Column(name = "cumparator_adresa", nullable = false, columnDefinition = "TEXT")
    private String cumparatorAdresa;

    @Column(name = "total_fara_tva", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalFaraTva = BigDecimal.ZERO;

    @Column(name = "total_tva", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalTva = BigDecimal.ZERO;

    @Column(name = "total_plata", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalPlata = BigDecimal.ZERO;

    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numarLinie ASC")
    @Builder.Default
    @JsonIgnore
    private List<LinieFactura> linii = new ArrayList<>();
}
