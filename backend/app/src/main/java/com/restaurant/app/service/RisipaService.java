package com.restaurant.app.service;

import com.restaurant.app.dto.RisipaResponse;
import com.restaurant.app.entity.Inventar;
import com.restaurant.app.entity.Risipa;
import com.restaurant.app.repository.InventarRepository;
import com.restaurant.app.repository.RisipaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RisipaService {

    private final RisipaRepository risipaRepository;
    private final InventarRepository inventarRepository;

    public List<RisipaResponse> listeaza(LocalDate deLa, LocalDate panaLa) {
        if (deLa != null && panaLa != null && deLa.isAfter(panaLa)) {
            throw new IllegalArgumentException("Data de început nu poate fi după data de sfârșit");
        }
        return risipaRepository.findAllWithDetails(deLa, panaLa)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public RisipaResponse gaseste(Long id) {
        return toResponse(gasesteEntitate(id));
    }

    @Transactional
    public RisipaResponse adauga(Long inventarId, LocalDate dataRisipa, BigDecimal cantitate,
                                 String unitateMasura, String motiv) {
        valideaza(inventarId, dataRisipa, cantitate, unitateMasura);
        if (risipaRepository.findByInventar_IdAndDataRisipa(inventarId, dataRisipa).isPresent()) {
            throw new IllegalArgumentException("Există deja o înregistrare de risipă pentru acest ingredient în data selectată");
        }

        Inventar ingredient = gasesteIngredient(inventarId);
        String unitateCurata = unitateMasura.trim();
        BigDecimal cantitateInStoc = converteste(cantitate, unitateCurata, ingredient.getUnitateMasura());

        scadeStoc(ingredient, cantitateInStoc);

        Risipa risipa = new Risipa();
        risipa.setInventar(ingredient);
        risipa.setDataRisipa(dataRisipa);
        risipa.setCantitate(cantitate);
        risipa.setUnitateMasura(unitateCurata);
        risipa.setMotiv(curataText(motiv));

        return toResponse(risipaRepository.save(risipa));
    }

    @Transactional
    public RisipaResponse modifica(Long id, Long inventarId, LocalDate dataRisipa, BigDecimal cantitate,
                                   String unitateMasura, String motiv) {
        valideaza(inventarId, dataRisipa, cantitate, unitateMasura);
        Risipa risipa = gasesteEntitate(id);

        risipaRepository.findByInventar_IdAndDataRisipa(inventarId, dataRisipa)
                .filter(alta -> !alta.getId().equals(id))
                .ifPresent(alta -> {
                    throw new IllegalArgumentException("Există deja o înregistrare de risipă pentru acest ingredient în data selectată");
                });

        // Restabilim stocul vechi înainte de a scădea noua cantitate
        Inventar ingredientVechi = risipa.getInventar();
        BigDecimal cantitateVecheInStoc = converteste(
                risipa.getCantitate(),
                risipa.getUnitateMasura(),
                ingredientVechi.getUnitateMasura()
        );
        ingredientVechi.setCantitate(ingredientVechi.getCantitate().add(cantitateVecheInStoc));

        Inventar ingredientNou = ingredientVechi.getId().equals(inventarId)
                ? ingredientVechi
                : gasesteIngredient(inventarId);

        String unitateCurata = unitateMasura.trim();
        BigDecimal cantitateNouaInStoc = converteste(cantitate, unitateCurata, ingredientNou.getUnitateMasura());
        scadeStoc(ingredientNou, cantitateNouaInStoc);

        risipa.setInventar(ingredientNou);
        risipa.setDataRisipa(dataRisipa);
        risipa.setCantitate(cantitate);
        risipa.setUnitateMasura(unitateCurata);
        risipa.setMotiv(curataText(motiv));

        return toResponse(risipaRepository.save(risipa));
    }

    @Transactional
    public void sterge(Long id) {
        Risipa risipa = gasesteEntitate(id);
        Inventar ingredient = risipa.getInventar();
        BigDecimal cantitateInStoc = converteste(
                risipa.getCantitate(),
                risipa.getUnitateMasura(),
                ingredient.getUnitateMasura()
        );
        ingredient.setCantitate(ingredient.getCantitate().add(cantitateInStoc));
        risipaRepository.delete(risipa);
    }

    private Risipa gasesteEntitate(Long id) {
        return risipaRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Înregistrarea de risipă " + id + " nu există"));
    }

    private Inventar gasesteIngredient(Long id) {
        return inventarRepository.findById(id)
                .filter(ingredient -> !Boolean.TRUE.equals(ingredient.getDeleted()))
                .orElseThrow(() -> new IllegalArgumentException("Ingredientul de inventar " + id + " nu există"));
    }

    private void scadeStoc(Inventar ingredient, BigDecimal cantitateDeScazut) {
        BigDecimal stocNou = ingredient.getCantitate().subtract(cantitateDeScazut);
        if (stocNou.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Stoc insuficient pentru '" + ingredient.getDenumire() + "' (disponibil: "
                            + ingredient.getCantitate().stripTrailingZeros().toPlainString()
                            + " " + ingredient.getUnitateMasura() + ")"
            );
        }
        ingredient.setCantitate(stocNou);
    }

    private BigDecimal converteste(BigDecimal cantitate, String din, String in) {
        if (in == null || in.isBlank()) {
            return cantitate;
        }
        String uDin = din.trim().toLowerCase(Locale.ROOT);
        String uIn = in.trim().toLowerCase(Locale.ROOT);
        if (uDin.equals(uIn)) {
            return cantitate;
        }

        if (uDin.equals("g") && uIn.equals("kg")) {
            return cantitate.divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP);
        }
        if (uDin.equals("kg") && uIn.equals("g")) {
            return cantitate.multiply(BigDecimal.valueOf(1000));
        }
        if (uDin.equals("ml") && uIn.equals("l")) {
            return cantitate.divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP);
        }
        if (uDin.equals("l") && uIn.equals("ml")) {
            return cantitate.multiply(BigDecimal.valueOf(1000));
        }
        if (uDin.equals("cl") && uIn.equals("l")) {
            return cantitate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);
        }
        if (uDin.equals("l") && uIn.equals("cl")) {
            return cantitate.multiply(BigDecimal.valueOf(100));
        }
        if (uDin.equals("ml") && uIn.equals("cl")) {
            return cantitate.divide(BigDecimal.valueOf(10), 6, RoundingMode.HALF_UP);
        }
        if (uDin.equals("cl") && uIn.equals("ml")) {
            return cantitate.multiply(BigDecimal.valueOf(10));
        }

        throw new IllegalArgumentException(
                "Unitatea '" + din + "' nu este compatibilă cu unitatea din inventar ('" + in + "')"
        );
    }

    private void valideaza(Long inventarId, LocalDate dataRisipa, BigDecimal cantitate, String unitateMasura) {
        if (inventarId == null || inventarId <= 0) throw new IllegalArgumentException("Ingredientul este obligatoriu");
        if (dataRisipa == null) throw new IllegalArgumentException("Data risipei este obligatorie");
        if (cantitate == null || cantitate.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Cantitatea trebuie să fie pozitivă");
        if (unitateMasura == null || unitateMasura.isBlank()) throw new IllegalArgumentException("Unitatea de măsură este obligatorie");
    }

    private String curataText(String text) {
        return (text != null && !text.isBlank()) ? text.trim() : null;
    }

    private RisipaResponse toResponse(Risipa r) {
        return new RisipaResponse(
                r.getId(),
                r.getInventar().getId(),
                r.getInventar().getDenumire(),
                r.getDataRisipa(),
                r.getCantitate(),
                r.getUnitateMasura(),
                r.getInventar().getUnitateMasura(),
                r.getMotiv()
        );
    }
}