package com.restaurant.handler;

import com.restaurant.model.comanda.Comanda;
import com.restaurant.model.comanda.CiornaFactura;
import java.util.List;

public record DateReincarcate(
        Comanda comanda,
        List<CiornaFactura> ciorne
) {}