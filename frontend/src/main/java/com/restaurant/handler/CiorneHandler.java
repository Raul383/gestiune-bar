
package com.restaurant.handler;

import com.restaurant.model.comanda.ProdusComanda;
import com.restaurant.model.comanda.CiornaFactura;
import com.restaurant.model.comanda.CiornaFacturaLinie;

import java.math.BigDecimal;
import java.util.*;

public class CiorneHandler {

    public RezultatIncarcareCiorne reconstruiesteCiorne(
            List<ProdusComanda> produseInitiale,
            List<CiornaFactura> ciorne) {

        Map<String, BigDecimal> cantitatiRamase =
                calculeazaCantitatiRamase(produseInitiale, ciorne);

        Map<Integer, List<ProdusComanda>> produsePeFacturi =
                new LinkedHashMap<>();

        int numarMaximFactura = 0;

        if (ciorne != null) {
            for (CiornaFactura ciorna : ciorne) {

                int numarFactura = ciorna.getNumarCiorna();
                numarMaximFactura = Math.max(
                        numarMaximFactura,
                        numarFactura
                );

                List<ProdusComanda> produseFactura =
                        new ArrayList<>();

                for (CiornaFacturaLinie linie : ciorna.getLinii()) {

                    String produsId = String.valueOf(
                            linie.getComandaLinieId()
                    );

                    ProdusComanda original = gasesteProdus(
                            produseInitiale,
                            produsId
                    );

                    produseFactura.add(new ProdusComanda(
                            original.getId(),
                            original.getMeniuId(),
                            linie.getDenumireProdus(),
                            original.getCategorie(),
                            linie.getCantitate(),
                            original.getUnitateMasura(),
                            linie.getPretUnitar(),
                            linie.getCotaTva(),
                            null,
                            null,
                            original.getObservatii()
                    ));
                }

                produsePeFacturi.put(
                        numarFactura,
                        produseFactura
                );
            }
        }

        List<ProdusComanda> produseRamase = new ArrayList<>();

        for (ProdusComanda original : produseInitiale) {

            BigDecimal cantitateRamasa =
                    cantitatiRamase.get(original.getId());

            if (cantitateRamasa.compareTo(BigDecimal.ZERO) > 0) {

                produseRamase.add(new ProdusComanda(
                        original.getId(),
                        original.getMeniuId(),
                        original.getNume(),
                        original.getCategorie(),
                        cantitateRamasa,
                        original.getUnitateMasura(),
                        original.getPretUnitar(),
                        original.getCotaTva(),
                        null,
                        null,
                        original.getObservatii()
                ));
            }
        }

        return new RezultatIncarcareCiorne(
                produsePeFacturi,
                produseRamase,
                numarMaximFactura
        );
    }

    private Map<String, BigDecimal> calculeazaCantitatiRamase(
            List<ProdusComanda> produseInitiale,
            List<CiornaFactura> ciorne) {

        Map<String, BigDecimal> cantitatiRamase = new HashMap<>();

        for (ProdusComanda produs : produseInitiale) {
            cantitatiRamase.put(
                    produs.getId(),
                    produs.getCantitate()
            );
        }

        if (ciorne == null) {
            return cantitatiRamase;
        }

        for (CiornaFactura ciorna : ciorne) {
            for (CiornaFacturaLinie linie : ciorna.getLinii()) {

                String produsId = String.valueOf(
                        linie.getComandaLinieId()
                );

                BigDecimal cantitateRamasa =
                        cantitatiRamase.get(produsId);

                if (cantitateRamasa == null) {
                    throw new IllegalStateException(
                            "Linia " + produsId
                            + " nu există în comanda curentă."
                    );
                }

                BigDecimal cantitateAlocata = linie.getCantitate();

                if (cantitateAlocata.compareTo(cantitateRamasa) > 0) {
                    throw new IllegalStateException(
                            "Cantitatea repartizată depășește cantitatea "
                            + "comandată pentru produsul "
                            + linie.getDenumireProdus()
                    );
                }

                cantitatiRamase.put(
                        produsId,
                        cantitateRamasa.subtract(cantitateAlocata)
                );
            }
        }

        return cantitatiRamase;
    }

    private ProdusComanda gasesteProdus(
            List<ProdusComanda> produse,
            String produsId) {

        return produse.stream()
                .filter(p -> p.getId().equals(produsId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Produsul " + produsId
                        + " nu există în comanda curentă."
                ));
    }
}
