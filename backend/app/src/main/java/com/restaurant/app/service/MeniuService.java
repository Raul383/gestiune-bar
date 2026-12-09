package com.restaurant.app.service;

import com.restaurant.app.entity.Meniu;
import com.restaurant.app.repository.MeniuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MeniuService {

    private final MeniuRepository meniuRepository;

    // Toate produsele care nu sunt șterse (pentru ecranul managerului)
    public List<Meniu> listeazaTot() {
        return meniuRepository.findByDeletedFalse();
    }

    // Doar produsele care se pot comanda acum (pentru ospătar)
    public List<Meniu> listeazaDisponibile() {
        return meniuRepository.findByDeletedFalseAndDisponibilTrue();
    }

    public Meniu gaseste(Long id) {
        return meniuRepository.findById(id)
                .filter(m -> !m.getDeleted())
                .orElseThrow(() -> new IllegalArgumentException("Produsul " + id + " nu există"));
    }

    @Transactional
    public Meniu adauga(Meniu produs) {
        valideaza(produs);
        return meniuRepository.save(produs);
    }

    @Transactional
    public Meniu modifica(Long id, Meniu nou) {
        valideaza(nou);
        Meniu existent = gaseste(id);
        existent.setDenumire(nou.getDenumire());
        existent.setDescriere(nou.getDescriere());
        existent.setCategorie(nou.getCategorie());
        existent.setPret(nou.getPret());
        existent.setCotaTva(nou.getCotaTva());
        existent.setUnitateMasura(nou.getUnitateMasura());
        existent.setImagine(nou.getImagine());
        return meniuRepository.save(existent);
    }

    @Transactional
    public Meniu schimbaPret(Long id, BigDecimal pretNou) {
        if (pretNou == null || pretNou.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Prețul trebuie să fie pozitiv");
        }
        Meniu produs = gaseste(id);
        produs.setPret(pretNou);
        return meniuRepository.save(produs);
    }

    // Dezactivare: nu se mai poate comanda, dar rămâne în meniu (ex: epuizat)
    @Transactional
    public Meniu seteazaDisponibil(Long id, boolean disponibil) {
        Meniu produs = gaseste(id);
        produs.setDisponibil(disponibil);
        return meniuRepository.save(produs);
    }

    // Ștergere logică: scos din meniu, dar rămâne în istoric (CNF3)
    @Transactional
    public void sterge(Long id) {
        Meniu produs = gaseste(id);
        produs.setDeleted(true);
        produs.setDeletedAt(LocalDateTime.now());
        meniuRepository.save(produs);
    }

    private void valideaza(Meniu produs) {
        if (produs.getDenumire() == null || produs.getDenumire().isBlank()) {
            throw new IllegalArgumentException("Denumirea este obligatorie");
        }
        if (produs.getPret() == null || produs.getPret().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Prețul trebuie să fie pozitiv");
        }
    }
}