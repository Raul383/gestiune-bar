package com.restaurant.app.service;

import com.restaurant.app.entity.Inventar;
import com.restaurant.app.entity.Meniu;
import com.restaurant.app.entity.Reteta;
import com.restaurant.app.repository.InventarRepository;
import com.restaurant.app.repository.RetetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetetaService {

    private final RetetaRepository retetaRepository;
    private final InventarRepository inventarRepository;

    public List<Reteta> listeaza(Long meniuId) {
        return meniuId == null
                ? retetaRepository.findAll()
                : retetaRepository.findByMeniu_IdOrderByIdAsc(meniuId);
    }

    public Reteta gaseste(Long id) {
        return retetaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rețeta " + id + " nu există"));
    }

    @Transactional
    public Reteta adauga(Long meniuId, Long inventarId, BigDecimal cantitate,
                         String unitateMasura, String observatii) {
        valideaza(meniuId, inventarId, cantitate, unitateMasura);
        if (retetaRepository.findByMeniu_IdAndInventar_Id(meniuId, inventarId).isPresent()) {
            throw new IllegalArgumentException("Ingredientul există deja în rețeta acestui produs");
        }
        Reteta reteta = new Reteta();
        reteta.setMeniu(new Meniu());
        reteta.getMeniu().setId(meniuId);
        reteta.setInventar(gasesteIngredient(inventarId));
        reteta.setCantitate(cantitate);
        reteta.setUnitateMasura(unitateMasura.trim());
        reteta.setObservatii(observatii);
        return retetaRepository.save(reteta);
    }

    @Transactional
    public Reteta modifica(Long id, Long meniuId, Long inventarId, BigDecimal cantitate,
                           String unitateMasura, String observatii) {
        valideaza(meniuId, inventarId, cantitate, unitateMasura);
        Reteta reteta = gaseste(id);
        retetaRepository.findByMeniu_IdAndInventar_Id(meniuId, inventarId)
                .filter(alta -> !alta.getId().equals(id))
                .ifPresent(alta -> { throw new IllegalArgumentException("Ingredientul există deja în rețeta acestui produs"); });
        reteta.setMeniu(new Meniu());
        reteta.getMeniu().setId(meniuId);
        reteta.setInventar(gasesteIngredient(inventarId));
        reteta.setCantitate(cantitate);
        reteta.setUnitateMasura(unitateMasura.trim());
        reteta.setObservatii(observatii);
        return retetaRepository.save(reteta);
    }

    @Transactional
    public void sterge(Long id) {
        retetaRepository.delete(gaseste(id));
    }

    private Inventar gasesteIngredient(Long id) {
        return inventarRepository.findById(id)
                .filter(ingredient -> !Boolean.TRUE.equals(ingredient.getDeleted()))
                .orElseThrow(() -> new IllegalArgumentException("Ingredientul de inventar " + id + " nu există"));
    }

    private void valideaza(Long meniuId, Long inventarId, BigDecimal cantitate, String unitateMasura) {
        if (meniuId == null || meniuId <= 0) throw new IllegalArgumentException("Produsul din meniu este obligatoriu");
        if (inventarId == null || inventarId <= 0) throw new IllegalArgumentException("Ingredientul este obligatoriu");
        if (cantitate == null || cantitate.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Cantitatea trebuie să fie pozitivă");
        if (unitateMasura == null || unitateMasura.isBlank()) throw new IllegalArgumentException("Unitatea de măsură este obligatorie");
    }
}