package com.restaurant.app.service;

import com.restaurant.app.entity.Factura;
import com.restaurant.app.repository.FacturiRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class FacturiService {

    private final FacturiRepository facturiRepository;

    public FacturiService(FacturiRepository facturiRepository) {
        this.facturiRepository = facturiRepository;
    }

    public List<Factura> cautaFacturi(String seria, String numar, String client,
                                    LocalDate dataDeLa, LocalDate dataPanaLa) {
        Specification<Factura> spec = (root, query, cb) -> {
            List<Predicate> conditii = new ArrayList<>();

            if (seria != null && !seria.isBlank()) {
                conditii.add(cb.equal(
                        cb.upper(root.get("seria")),
                        seria.trim().toUpperCase(Locale.ROOT)
                ));
            }

            if (numar != null && !numar.isBlank()) {
                conditii.add(cb.like(
                        cb.lower(root.get("numar")),
                        "%" + numar.trim().toLowerCase(Locale.ROOT) + "%"
                ));
            }

            if (client != null && !client.isBlank()) {
                String numeClient = "%" + client.trim().toLowerCase(Locale.ROOT) + "%";
                conditii.add(cb.like(cb.lower(root.get("cumparatorDenumire")), numeClient));
            }

            if (dataDeLa != null) {
                LocalDateTime inceput = dataDeLa.atStartOfDay();
                conditii.add(cb.greaterThanOrEqualTo(root.get("dataEmiterii"), inceput));
            }

            if (dataPanaLa != null) {
                // Include toată ziua selectată, indiferent de ora facturii.
                LocalDate ziuaUrmatoare = dataPanaLa.plusDays(1);
                LocalDateTime sfarsit = ziuaUrmatoare.atStartOfDay();
                conditii.add(cb.lessThan(root.get("dataEmiterii"), sfarsit));
            }

            if (query != null) {
                query.orderBy(cb.desc(root.get("dataEmiterii")), cb.desc(root.get("id")));
            }

            return cb.and(conditii.toArray(new Predicate[0]));
        };

        return facturiRepository.findAll(spec);
    }

    public Factura gasesteDupaId(Long id) {
        Optional<Factura> factura = facturiRepository.findCuLiniiById(id);
        return factura.orElse(null);
    }
}
