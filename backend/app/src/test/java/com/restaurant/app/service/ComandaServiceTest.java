package com.restaurant.app.service;

import com.restaurant.app.dto.ComandaResponse;
import com.restaurant.app.entity.Comanda;
import com.restaurant.app.entity.ComandaLinie;
import com.restaurant.app.entity.Meniu;
import com.restaurant.app.repository.ComandaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComandaServiceTest {

    @Mock ComandaRepository repository;
    @InjectMocks
    ComandaService service;

    @Test
    void totalulFolosestePretulSalvatPeLinie() {
        Meniu produs = new Meniu();
        produs.setId(2L);
        produs.setPret(new BigDecimal("99.00")); // pretul schimbat ulterior

        ComandaLinie linie = new ComandaLinie();
        linie.setMeniu(produs);
        linie.setCantitate(new BigDecimal("2"));
        linie.setPretUnitar(new BigDecimal("10.00"));
        linie.setCotaTva(new BigDecimal("21.00"));

        Comanda comanda = new Comanda();
        comanda.setId(1L);
        comanda.setStatus(Comanda.StatusComanda.deschisa);
        comanda.getLinii().add(linie);
        when(repository.findDetaliiById(1L)).thenReturn(Optional.of(comanda));

        ComandaResponse raspuns = service.getComandaById(1L);

        assertEquals(new BigDecimal("20.00"), raspuns.totalFaraTva());
        assertEquals(new BigDecimal("24.20"), raspuns.totalCuTva());
    }
}