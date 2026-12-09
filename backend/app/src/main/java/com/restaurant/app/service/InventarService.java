package com.restaurant.app.service;

import com.restaurant.app.entity.Inventar;
import com.restaurant.app.repository.InventarRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventarService {

    private final InventarRepository inventarRepository;

    public List<Inventar> cautaInventar(String denumire, Boolean doarStocCritic) {
        Specification<Inventar> spec = (root, query, cb) -> {
            List<Predicate> conditii = new ArrayList<>();

            // Excludem produsele șterse logic
            conditii.add(cb.isFalse(root.get("deleted")));

            if (denumire != null && !denumire.isBlank()) {
                String pattern = "%" + denumire.trim().toLowerCase(Locale.ROOT) + "%";
                conditii.add(cb.like(cb.lower(root.get("denumire")), pattern));
            }

            if (Boolean.TRUE.equals(doarStocCritic)) {
                conditii.add(cb.lessThanOrEqualTo(root.get("cantitate"), root.get("stocMinim")));
            }

            if (query != null) {
                query.orderBy(cb.asc(root.get("denumire")));
            }

            return cb.and(conditii.toArray(new Predicate[0]));
        };

        return inventarRepository.findAll(spec);
    }

    public Inventar gaseste(Long id) {
        return inventarRepository.findById(id)
                .filter(item -> !Boolean.TRUE.equals(item.getDeleted()))
                .orElseThrow(() -> new IllegalArgumentException("Elementul de inventar " + id + " nu există"));
    }

    @Transactional
    public Inventar adauga(Inventar produs) {
        valideaza(produs);
        produs.setId(null);
        produs.setDeleted(false);
        produs.setDeletedAt(null);
        if (produs.getCantitate() == null) {
            produs.setCantitate(BigDecimal.ZERO);
        }
        if (produs.getStocMinim() == null) {
            produs.setStocMinim(BigDecimal.ZERO);
        }
        return inventarRepository.save(produs);
    }

    @Transactional
    public Inventar modifica(Long id, Inventar nou) {
        valideaza(nou);
        Inventar existent = gaseste(id);
        existent.setDenumire(nou.getDenumire().trim());
        existent.setUnitateMasura(nou.getUnitateMasura().trim());
        if (nou.getCantitate() != null) {
            existent.setCantitate(nou.getCantitate());
        }
        if (nou.getStocMinim() != null) {
            existent.setStocMinim(nou.getStocMinim());
        }
        existent.setPretAchizitie(nou.getPretAchizitie());
        return inventarRepository.save(existent);
    }

    @Transactional
    public Inventar aprovizioneaza(Long id, BigDecimal cantitateAdaugata, BigDecimal pretNouAchizitie) {
        if (cantitateAdaugata == null || cantitateAdaugata.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cantitatea adăugată trebuie să fie pozitivă");
        }
        Inventar existent = gaseste(id);
        existent.setCantitate(existent.getCantitate().add(cantitateAdaugata));

        if (pretNouAchizitie != null && pretNouAchizitie.compareTo(BigDecimal.ZERO) >= 0) {
            existent.setPretAchizitie(pretNouAchizitie);
        }

        return inventarRepository.save(existent);
    }

    @Transactional
    public Inventar scadeStoc(Long id, BigDecimal cantitateScazuta) {
        if (cantitateScazuta == null || cantitateScazuta.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cantitatea scăzută trebuie să fie pozitivă");
        }
        Inventar existent = gaseste(id);
        BigDecimal nouStoc = existent.getCantitate().subtract(cantitateScazuta);
        if (nouStoc.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Stoc insuficient pentru: " + existent.getDenumire());
        }
        existent.setCantitate(nouStoc);
        return inventarRepository.save(existent);
    }

    @Transactional
    public void sterge(Long id) {
        Inventar existent = gaseste(id);
        existent.setDeleted(true);
        existent.setDeletedAt(LocalDateTime.now());
        inventarRepository.save(existent);
    }

    private void valideaza(Inventar produs) {
        if (produs.getDenumire() == null || produs.getDenumire().isBlank()) {
            throw new IllegalArgumentException("Denumirea este obligatorie");
        }
        if (produs.getUnitateMasura() == null || produs.getUnitateMasura().isBlank()) {
            throw new IllegalArgumentException("Unitatea de măsură este obligatorie");
        }
        if (produs.getCantitate() != null && produs.getCantitate().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cantitatea nu poate fi negativă");
        }
        if (produs.getStocMinim() != null && produs.getStocMinim().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Stocul minim nu poate fi negativ");
        }
        if (produs.getPretAchizitie() != null && produs.getPretAchizitie().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Prețul de achiziție nu poate fi negativ");
        }
    }
}