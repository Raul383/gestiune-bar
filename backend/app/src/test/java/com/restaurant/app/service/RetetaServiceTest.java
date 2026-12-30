package com.restaurant.app.service;

import com.restaurant.app.dto.RetetaResponse;
import com.restaurant.app.entity.Inventar;
import com.restaurant.app.entity.Meniu;
import com.restaurant.app.entity.Reteta;
import com.restaurant.app.repository.InventarRepository;
import com.restaurant.app.repository.MeniuRepository;
import com.restaurant.app.repository.RetetaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RetetaServiceTest {

    @Mock RetetaRepository retete;
    @Mock MeniuRepository meniu;
    @Mock InventarRepository inventar;
    @InjectMocks RetetaService service;

    private Meniu produs;
    private Inventar ingredient;

    @BeforeEach
    void pregatesteDatele() {
        produs = new Meniu();
        produs.setId(1L);
        produs.setDenumire("Mojito");

        ingredient = new Inventar();
        ingredient.setId(2L);
        ingredient.setDenumire("Rom alb");
        ingredient.setUnitateMasura("l");
        ingredient.setDeleted(false);

        when(meniu.findById(1L)).thenReturn(Optional.of(produs));
        when(inventar.findById(2L)).thenReturn(Optional.of(ingredient));
        when(retete.save(any(Reteta.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void adaugaRetetaCurataDateleSiConstruiesteRaspunsul() {
        when(retete.findByMeniu_IdAndInventar_Id(1L, 2L)).thenReturn(Optional.empty());

        RetetaResponse raspuns = service.adauga(
                1L, 2L, new BigDecimal("0.050"), " l ", "  ingredient principal  ");

        assertEquals(1L, raspuns.meniuId());
        assertEquals(2L, raspuns.inventarId());
        assertEquals("l", raspuns.unitateMasura());
        assertEquals("ingredient principal", raspuns.observatii());
        assertEquals(new BigDecimal("0.050"), raspuns.cantitate());
    }

    @Test
    void respingeIngredientDuplicat() {
        when(retete.findByMeniu_IdAndInventar_Id(1L, 2L))
                .thenReturn(Optional.of(new Reteta()));

        assertThrows(IllegalArgumentException.class,
                () -> service.adauga(1L, 2L, BigDecimal.ONE, "l", null));

        verify(retete, never()).save(any());
    }

    @Test
    void respingeUnitateIncompatibila() {
        when(retete.findByMeniu_IdAndInventar_Id(1L, 2L)).thenReturn(Optional.empty());

        IllegalArgumentException exceptie = assertThrows(IllegalArgumentException.class,
                () -> service.adauga(1L, 2L, BigDecimal.ONE, "kg", null));

        assertTrue(exceptie.getMessage().contains("nu este compatibilă"));
        verify(retete, never()).save(any());
    }

    @Test
    void respingeIngredientSters() {
        ingredient.setDeleted(true);
        when(retete.findByMeniu_IdAndInventar_Id(1L, 2L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.adauga(1L, 2L, BigDecimal.ONE, "l", null));

        verify(retete, never()).save(any());
    }

    @Test
    void respingeCantitateInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> service.adauga(1L, 2L, BigDecimal.ZERO, "l", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.adauga(1L, 2L, BigDecimal.ONE, " ", null));

        verifyNoInteractions(retete, meniu, inventar);
    }

    @Test
    void listeazaToateReteteleSauPeCeleAleUnuiProdus() {
        Reteta reteta = reteta(10L);
        when(retete.findAllWithDetails()).thenReturn(List.of(reteta));
        when(retete.findByMeniuIdWithDetails(1L)).thenReturn(List.of(reteta));

        assertEquals(1, service.listeaza(null).size());
        assertEquals(10L, service.listeaza(1L).get(0).id());
        verify(retete).findAllWithDetails();
        verify(retete).findByMeniuIdWithDetails(1L);
    }

    @Test
    void stergeRetetaExistenta() {
        Reteta reteta = reteta(10L);
        when(retete.findByIdWithDetails(10L)).thenReturn(Optional.of(reteta));

        service.sterge(10L);

        verify(retete).delete(reteta);
    }

    @Test
    void gasesteRetetaInexistentaAruncaExceptie() {
        when(retete.findByIdWithDetails(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.gaseste(99L));
    }

    private Reteta reteta(Long id) {
        Reteta reteta = new Reteta();
        reteta.setId(id);
        reteta.setMeniu(produs);
        reteta.setInventar(ingredient);
        reteta.setCantitate(new BigDecimal("0.050"));
        reteta.setUnitateMasura("l");
        reteta.setObservatii("test");
        return reteta;
    }
}
