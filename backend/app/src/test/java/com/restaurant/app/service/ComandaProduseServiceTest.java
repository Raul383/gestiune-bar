package com.restaurant.app.service;

import com.restaurant.app.entity.*;
import com.restaurant.app.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ComandaProduseServiceTest {

    @Mock ComandaRepository comenzi;
    @Mock ComandaLinieRepository linii;
    @Mock MeniuRepository meniu;
    @Mock MasaRepository mese;
    @Mock RetetaRepository retete;
    @Mock InventarRepository inventar;
    @Mock CiornaFacturaLinieRepository liniiCiorne;
    @Mock
    ComandaService comandaService;
    @Mock JdbcTemplate jdbc;

    @InjectMocks
    ComandaProduseService service;

    Comanda comanda;
    Meniu produs;
    Inventar ingredient;

    @BeforeEach
    void pregateste() {
        comanda = new Comanda();
        comanda.setId(1L);
        comanda.setStatus(Comanda.StatusComanda.deschisa);

        produs = new Meniu();
        produs.setId(2L);
        produs.setPret(new BigDecimal("10.00"));
        produs.setCotaTva(new BigDecimal("9.00"));
        produs.setDisponibil(true);
        produs.setDeleted(false);

        ingredient = new Inventar();
        ingredient.setId(3L);
        ingredient.setDenumire("Suc");
        ingredient.setUnitateMasura("buc");
        ingredient.setCantitate(new BigDecimal("10"));

        Reteta reteta = new Reteta();
        reteta.setInventar(ingredient);
        reteta.setCantitate(BigDecimal.ONE);
        reteta.setUnitateMasura("buc");

        when(comenzi.findByIdForUpdate(1L)).thenReturn(Optional.of(comanda));
        when(meniu.findById(2L)).thenReturn(Optional.of(produs));
        when(retete.findByMeniu_IdOrderByIdAsc(2L)).thenReturn(List.of(reteta));
        when(inventar.findByIdForUpdate(3L)).thenReturn(Optional.of(ingredient));
        when(linii.save(any(ComandaLinie.class))).thenAnswer(i -> i.getArgument(0));
        when(liniiCiorne.cantitateRepartizata(any())).thenReturn(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("T1: doua unitati din stoc 10 lasa stoc 8")
    void adaugareScadeStocul() {
        service.plus(1L, 2L);
        service.plus(1L, 2L);

        assertEquals(0, ingredient.getCantitate().compareTo(new BigDecimal("8")));
        assertEquals(1, comanda.getLinii().size());
        assertEquals(0, comanda.getLinii().get(0).getCantitate().compareTo(new BigDecimal("2")));
    }

    @Test
    @DisplayName("T2: fara stoc, adaugarea este refuzata")
    void stocInsuficient() {
        ingredient.setCantitate(BigDecimal.ZERO);

        assertThrows(ResponseStatusException.class, () -> service.plus(1L, 2L));

        assertEquals(0, ingredient.getCantitate().signum());
        assertTrue(comanda.getLinii().isEmpty());
    }

    @Test
    @DisplayName("T3: eliminarea liniei restituie stocul")
    void scadereRestituieStocul() {
        service.plus(1L, 2L);
        service.minus(1L, 2L);

        assertEquals(0, ingredient.getCantitate().compareTo(new BigDecimal("10")));
        assertTrue(comanda.getLinii().isEmpty());
    }

    @Test
    @DisplayName("T4: linia existenta pastreaza pretul vechi")
    void pretVechiPastrat() {
        service.plus(1L, 2L);
        produs.setPret(new BigDecimal("15.00"));
        service.plus(1L, 2L);

        assertEquals(2, comanda.getLinii().size());
        assertEquals(new BigDecimal("10.00"), comanda.getLinii().get(0).getPretUnitar());
        assertEquals(new BigDecimal("15.00"), comanda.getLinii().get(1).getPretUnitar());
    }

    @Test
    @DisplayName("Un produs indisponibil nu poate fi adaugat")
    void produsIndisponibil() {
        produs.setDisponibil(false);

        assertThrows(ResponseStatusException.class, () -> service.plus(1L, 2L));
    }
}