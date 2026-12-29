package com.restaurant;

import com.restaurant.controller.InterfataMeniuController;
import com.restaurant.dto.ComandaDto;
import com.restaurant.dto.ComandaLinieDto;
import com.restaurant.model.comanda.Comanda;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MeniuSiComandaFrontendTest {

    private static String normalizeaza(String text) throws Exception {
        var metoda = InterfataMeniuController.class
                .getDeclaredMethod("normalizeaza", String.class);
        metoda.setAccessible(true);
        return (String) metoda.invoke(null, text);
    }

    @Test
    void cautareaIgnoraDiacriticeleSiLiteleMari() throws Exception {
        assertEquals("bere la halba", normalizeaza("  Bere la Halbă "));
        assertEquals("", normalizeaza(null));
    }

    @Test
    void raspunsulApiDevineComanda() {
        BigDecimal doi = new BigDecimal("2");
        ComandaLinieDto linie = new ComandaLinieDto(5L, 2L, "Bere", "Bere", doi, "buc",
                BigDecimal.TEN, new BigDecimal("21"), new BigDecimal("20.00"),
                new BigDecimal("24.20"), null);
        ComandaDto dto = new ComandaDto(1L, "CMD-1", LocalDateTime.now(), "deschisa",
                List.of(linie), new BigDecimal("20.00"), new BigDecimal("24.20"));

        Comanda comanda = dto.toModel();

        assertEquals(1, comanda.getProduse().size());
        assertEquals(2L, comanda.getProduse().get(0).getMeniuId());
        assertEquals(doi, comanda.getProduse().get(0).getCantitate());
        assertEquals(new BigDecimal("24.20"), comanda.getTotalCuTva());
    }
}