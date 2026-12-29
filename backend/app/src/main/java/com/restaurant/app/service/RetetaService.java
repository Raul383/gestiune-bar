package com.restaurant.app.service;

import com.restaurant.app.dto.RetetaResponse;
import com.restaurant.app.entity.Inventar;
import com.restaurant.app.entity.Meniu;
import com.restaurant.app.entity.Reteta;
import com.restaurant.app.repository.InventarRepository;
import com.restaurant.app.repository.MeniuRepository;
import com.restaurant.app.repository.RetetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RetetaService {

    private final RetetaRepository retetaRepository;
    private final MeniuRepository meniuRepository;
    private final InventarRepository inventarRepository;

    public List<RetetaResponse> listeaza(Long meniuId) {
        List<Reteta> retete = (meniuId == null)
                ? retetaRepository.findAllWithDetails()
                : retetaRepository.findByMeniuIdWithDetails(meniuId);
        return retete.stream().map(this::toResponse).toList();
    }

    public RetetaResponse gaseste(Long id) {
        return toResponse(gasesteEntitate(id));
    }

    @Transactional
    public RetetaResponse adauga(Long meniuId, Long inventarId, BigDecimal cantitate,
                                 String unitateMasura, String observatii) {
        valideaza(meniuId, inventarId, cantitate, unitateMasura);
        if (retetaRepository.findByMeniu_IdAndInventar_Id(meniuId, inventarId).isPresent()) {
            throw new IllegalArgumentException("Ingredientul există deja în rețeta acestui produs");
        }

        Meniu meniu = gasesteMeniu(meniuId);
        Inventar ingredient = gasesteIngredient(inventarId);
        String unitateCurata = unitateMasura.trim();
        valideazaCompatibilitateUnitati(unitateCurata, ingredient.getUnitateMasura());

        Reteta reteta = new Reteta();
        reteta.setMeniu(meniu);
        reteta.setInventar(ingredient);
        reteta.setCantitate(cantitate);
        reteta.setUnitateMasura(unitateCurata);
        reteta.setObservatii(observatii != null && !observatii.isBlank() ? observatii.trim() : null);
        return toResponse(retetaRepository.save(reteta));
    }

    @Transactional
    public RetetaResponse modifica(Long id, Long meniuId, Long inventarId, BigDecimal cantitate,
                                   String unitateMasura, String observatii) {
        valideaza(meniuId, inventarId, cantitate, unitateMasura);
        Reteta reteta = gasesteEntitate(id);
        retetaRepository.findByMeniu_IdAndInventar_Id(meniuId, inventarId)
                .filter(alta -> !alta.getId().equals(id))
                .ifPresent(alta -> {
                    throw new IllegalArgumentException("Ingredientul există deja în rețeta acestui produs");
                });

        Meniu meniu = gasesteMeniu(meniuId);
        Inventar ingredient = gasesteIngredient(inventarId);
        String unitateCurata = unitateMasura.trim();
        valideazaCompatibilitateUnitati(unitateCurata, ingredient.getUnitateMasura());

        reteta.setMeniu(meniu);
        reteta.setInventar(ingredient);
        reteta.setCantitate(cantitate);
        reteta.setUnitateMasura(unitateCurata);
        reteta.setObservatii(observatii != null && !observatii.isBlank() ? observatii.trim() : null);
        return toResponse(retetaRepository.save(reteta));
    }

    @Transactional
    public void sterge(Long id) {
        retetaRepository.delete(gasesteEntitate(id));
    }

    private Reteta gasesteEntitate(Long id) {
        return retetaRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Rețeta " + id + " nu există"));
    }

    private Meniu gasesteMeniu(Long id) {
        return meniuRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produsul din meniu " + id + " nu există"));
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

    private void valideazaCompatibilitateUnitati(String unitateReteta, String unitateInventar) {
        if (unitateInventar == null || unitateInventar.isBlank()) {
            return;
        }
        String r = unitateReteta.trim().toLowerCase(Locale.ROOT);
        String i = unitateInventar.trim().toLowerCase(Locale.ROOT);

        boolean compatibil = r.equals(i)
                || ((r.equals("g") || r.equals("kg")) && (i.equals("g") || i.equals("kg")))
                || ((r.equals("ml") || r.equals("cl") || r.equals("l")) && (i.equals("ml") || i.equals("cl") || i.equals("l")));

        if (!compatibil) {
            throw new IllegalArgumentException(
                    "Unitatea '" + unitateReteta + "' nu este compatibilă cu unitatea din inventar ('" + unitateInventar + "')"
            );
        }
    }

    private RetetaResponse toResponse(Reteta r) {
        return new RetetaResponse(
                r.getId(),
                r.getMeniu().getId(),
                r.getMeniu().getDenumire(),
                r.getInventar().getId(),
                r.getInventar().getDenumire(),
                r.getCantitate(),
                r.getUnitateMasura(),
                r.getInventar().getUnitateMasura(),
                r.getObservatii()
        );
    }
}