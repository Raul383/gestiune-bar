package com.restaurant.api;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
//scris 4 DEC BIG 26 
// aceasta clasa este o clasa temporala ce ma ajuta sa verific cum imi merge intergata grafica de comenzi
// va fi stearsa in viitor
public class ApiComandaTest {

    public static List<Map<String, Object>> getProduse() {
        List<Map<String, Object>> produse = new ArrayList<>();


        produse.add(creeazaProdus("Pizza Margherita", "32.50", "2.0"));
        produse.add(creeazaProdus("Pizza Quattro Formaggi", "39.00", "1.0"));
        produse.add(creeazaProdus("Paste Carbonara", "35.50", "2.0"));
        produse.add(creeazaProdus("Paste Bolognese", "34.00", "1.0"));
        produse.add(creeazaProdus("Salată Caesar", "28.00", "1.0"));
        produse.add(creeazaProdus("Burger Classic", "36.50", "3.0"));
        produse.add(creeazaProdus("Cartofi prăjiți", "12.00", "0.5"));
        produse.add(creeazaProdus("Limonadă", "10.00", "2.0"));
        produse.add(creeazaProdus("Apă plată", "7.00", "1.0"));
        produse.add(creeazaProdus("Tiramisu", "18.50", "2.0"));

        return produse;
    }

    private static Map<String, Object> creeazaProdus(String nume, String pret, String cantitate) {
        Map<String, Object> produs = new LinkedHashMap<>();

        produs.put("produs", nume);
        produs.put("pret", new BigDecimal(pret));
        produs.put("cantitate", new BigDecimal(cantitate));

        return produs;
    }
}