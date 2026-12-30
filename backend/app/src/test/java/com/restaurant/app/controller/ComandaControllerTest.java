package com.restaurant.app.controller;

import com.restaurant.app.entity.Comanda;
import com.restaurant.app.entity.ComandaLinie;
import com.restaurant.app.entity.Meniu;
import com.restaurant.app.repository.ComandaRepository;
import com.restaurant.app.service.ComandaProduseService;
import com.restaurant.app.service.ComandaService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Optional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ComandaControllerTest {

    @Mock
    ComandaRepository comandaRepository;

    @Mock
    ComandaProduseService produseService;

    private MockMvc mockMvc;

    @BeforeEach
    void pregateste() {
        ComandaService comandaService = new ComandaService(comandaRepository);

        ComandaController controller = new ComandaController(
                comandaService, produseService
        );

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void comandaDupaIdReturneazaToateProdusele() throws Exception {
        Comanda comanda = new Comanda();
        comanda.setId(7L);
        comanda.setNumarComanda("CMD-007");

        comanda.getLinii().add(linie(1L, "Bere", 2, 10, 21));
        comanda.getLinii().add(linie(2L, "Cafea", 1, 8, 11));

        when(comandaRepository.findDetaliiById(7L))
                .thenReturn(Optional.of(comanda));

        mockMvc.perform(get("/api/comenzi/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.numarComanda").value("CMD-007"))
                .andExpect(jsonPath("$.produse.length()").value(2))
                .andExpect(jsonPath("$.produse[*].denumire",
                        containsInAnyOrder("Bere", "Cafea")))
                .andExpect(jsonPath("$.totalFaraTva").value(28.0))
                .andExpect(jsonPath("$.totalCuTva").value(33.08));
    }

    @Test
    void comandaInexistentaReturneaza404() throws Exception {

        when(comandaRepository.findDetaliiById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/comenzi/999"))
                .andExpect(status().isNotFound());
    }

    private ComandaLinie linie(Long meniuId, String denumire,
                               int cantitate, int pret, int tva) {

        Meniu produs = new Meniu();
        produs.setId(meniuId);
        produs.setDenumire(denumire);

        ComandaLinie linie = new ComandaLinie();
        linie.setMeniu(produs);
        linie.setCantitate(BigDecimal.valueOf(cantitate));
        linie.setPretUnitar(BigDecimal.valueOf(pret));
        linie.setCotaTva(BigDecimal.valueOf(tva));

        return linie;
    }
}