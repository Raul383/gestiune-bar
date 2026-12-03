package com.restaurant.app.service;

import com.restaurant.app.entity.Factura;
import com.restaurant.app.entity.Factura.MetodaPlata;
import com.restaurant.app.repository.FacturiRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class FacturiService {

    private final FacturiRepository facturiRepository;

    public FacturiService(FacturiRepository facturiRepository) {
        this.facturiRepository = facturiRepository;
    }

    public List<Factura> cautaFacturi(String seria, String numar, Long comandaId, String metodaPlata) {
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

            if (comandaId != null) {
                conditii.add(cb.equal(root.get("comanda").get("id"), comandaId));
            }

            if (metodaPlata != null && !metodaPlata.isBlank()) {
                MetodaPlata enumMetoda = parseazaMetodaPlata(metodaPlata.trim());
                if (enumMetoda != null) {
                    conditii.add(cb.equal(root.get("metodaPlata"), enumMetoda));
                }
            }

            if (query != null) {
                query.orderBy(cb.desc(root.get("dataEmiterii")), cb.desc(root.get("id")));
            }

            return cb.and(conditii.toArray(new Predicate[0]));
        };

        return facturiRepository.findAll(spec);
    }

    public Factura gasesteDupaId(Long id) {
        return facturiRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nu a fost găsită factura cu id-ul: " + id));
    }

    private MetodaPlata parseazaMetodaPlata(String valoare) {
        String normalizat = valoare.toUpperCase(Locale.ROOT);
        if ("ZZZ".equals(normalizat)) {
            return MetodaPlata.ZZZ;
        }
        return switch (normalizat) {
            case "10", "COD_10" -> MetodaPlata.COD_10;
            case "30", "COD_30" -> MetodaPlata.COD_30;
            case "42", "COD_42" -> MetodaPlata.COD_42;
            case "48", "COD_48" -> MetodaPlata.COD_48;
            case "68", "COD_68" -> MetodaPlata.COD_68;
            default -> throw new IllegalArgumentException("Metodă de plată invalidă: " + valoare);
        };
    }
}