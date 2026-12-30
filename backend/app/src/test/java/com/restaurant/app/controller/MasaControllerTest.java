package com.restaurant.app.controller;

import com.restaurant.app.entity.Masa;
import com.restaurant.app.repository.MasaRepository;
import com.restaurant.app.service.MasaService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MasaControllerTest {

    @Mock
    MasaRepository masaRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void pregateste() {
        MasaService masaService = new MasaService(masaRepository);

        MasaController controller = new MasaController(masaService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void meseleActiveIncludSiMeseleOcupate() throws Exception {

        Masa libera = masa(1L, false);
        Masa ocupata = masa(3L, true);

        when(masaRepository.findByDeletedFalse())
                .thenReturn(List.of(libera, ocupata));

        mockMvc.perform(get("/api/mese"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id",
                        containsInAnyOrder(1, 3)))
                .andExpect(jsonPath("$[*].ocupata",
                        containsInAnyOrder(false, true)))
                .andExpect(jsonPath("$[*].deleted",
                        containsInAnyOrder(false, false)));

        verify(masaRepository).findByDeletedFalse();
    }

    @Test
    void faraMeseActiveReturneazaListaGoala() throws Exception {

        when(masaRepository.findByDeletedFalse())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/mese"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(masaRepository).findByDeletedFalse();
    }

    private Masa masa(Long id, boolean ocupata) {

        Masa masa = new Masa();

        masa.setId(id);
        masa.setNume("M" + id);
        masa.setOcupata(ocupata);
        masa.setDeleted(false);

        return masa;
    }
}