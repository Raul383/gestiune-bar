package com.restaurant.app.service;

import com.restaurant.app.entity.Meniu;
import com.restaurant.app.repository.MeniuRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MeniuServiceTest {

    @Mock MeniuRepository repository;
    @InjectMocks
    MeniuService service;

    private Meniu produs(String denumire, String pret) {
        Meniu m = new Meniu();
        m.setDenumire(denumire);
        m.setPret(new BigDecimal(pret));
        return m;
    }

    @Test
    void adaugaProdusValid() {
        Meniu m = produs("Limonada", "15.00");
        when(repository.save(m)).thenReturn(m);

        assertSame(m, service.adauga(m));
    }

    @Test
    void refuzaDenumireGoala() {
        assertThrows(IllegalArgumentException.class, () -> service.adauga(produs("  ", "15")));
        verify(repository, never()).save(any());
    }

    @Test
    void refuzaPretZeroSauNegativ() {
        assertThrows(IllegalArgumentException.class, () -> service.adauga(produs("Apa", "0")));
        assertThrows(IllegalArgumentException.class, () -> service.adauga(produs("Apa", "-1")));
        verify(repository, never()).save(any());
    }

    @Test
    void modificaPretul() {
        Meniu existent = produs("Apa", "8");
        when(repository.findById(1L)).thenReturn(Optional.of(existent));

        service.modifica(1L, produs("Apa", "9"));

        assertEquals(new BigDecimal("9"), existent.getPret());
        verify(repository).save(existent);
    }

    @Test
    void stergereaEsteLogica() {
        Meniu existent = produs("Apa", "8");
        when(repository.findById(1L)).thenReturn(Optional.of(existent));

        service.sterge(1L);

        assertTrue(existent.getDeleted());
        assertNotNull(existent.getDeletedAt());
        verify(repository).save(existent);
    }

    @Test
    void produsulStersNuMaiPoateFiModificat() {
        Meniu sters = produs("Apa", "8");
        sters.setDeleted(true);
        when(repository.findById(1L)).thenReturn(Optional.of(sters));

        assertThrows(IllegalArgumentException.class,
                () -> service.seteazaDisponibil(1L, true));
    }
}