package com.restaurant.app.service;

import com.restaurant.app.dto.FacturaRequest;
import com.restaurant.app.entity.Comanda;
import com.restaurant.app.entity.Factura;
import com.restaurant.app.entity.LinieFactura;
import com.restaurant.app.repository.ComandaRepository;
import com.restaurant.app.repository.FacturiRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacturiServiceTest {

    @Mock FacturiRepository facturi;
    @Mock ComandaRepository comenzi;
    @InjectMocks FacturiService service;

    @Test
    void salveazaFacturaCalculeazaTotalurileSiNumereazaLiniile() {
        Comanda comanda = new Comanda();
        comanda.setId(7L);
        when(comenzi.findById(7L)).thenReturn(Optional.of(comanda));
        when(facturi.findBySeriaAndNumar("REST", "15")).thenReturn(Optional.empty());
        when(facturi.save(any(Factura.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FacturaRequest request = new FacturaRequest(7L, null, " 15 ", LocalDateTime.now(),
                "RO123", "Bar", "Adresa", null, null, null, null, List.of(
                new FacturaRequest.Linie("Bere", new BigDecimal("2"),
                        new BigDecimal("10.00"), new BigDecimal("21"), null),
                new FacturaRequest.Linie("Nachos", BigDecimal.ONE,
                        new BigDecimal("12.50"), new BigDecimal("11"), "fara sos")
        ));

        Factura factura = service.salveazaFactura(request);

        assertEquals("REST", factura.getSeria());
        assertEquals("15", factura.getNumar());
        assertEquals(new BigDecimal("32.50"), factura.getTotalFaraTva());
        assertEquals(new BigDecimal("5.58"), factura.getTotalTva());
        assertEquals(new BigDecimal("38.08"), factura.getTotalPlata());
        assertEquals(2, factura.getLinii().size());
        assertEquals(1, factura.getLinii().get(0).getNumarLinie());
        assertEquals(2, factura.getLinii().get(1).getNumarLinie());
        assertEquals(7L, factura.getLinii().get(0).getIdComanda());
        assertEquals("fara sos", factura.getLinii().get(1).getMentiuneSpeciala());
        verify(facturi).save(factura);
    }

    @Test
    void folosesteValorileImplicitePentruCampurileOptionale() {
        Comanda comanda = new Comanda();
        comanda.setId(7L);
        when(comenzi.findById(7L)).thenReturn(Optional.of(comanda));
        when(facturi.findBySeriaAndNumar("REST", "1")).thenReturn(Optional.empty());
        when(facturi.save(any(Factura.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Factura factura = service.salveazaFactura(request(List.of(
                new FacturaRequest.Linie("Apa", BigDecimal.ONE, BigDecimal.ZERO,
                        BigDecimal.ZERO, null)
        )));

        assertEquals("0000000000000", factura.getCumparatorCnp());
        assertEquals("Client Restaurant", factura.getCumparatorDenumire());
        assertEquals("", factura.getCumparatorAdresa());
        assertEquals("ZZZ", factura.getMetodaPlata());
    }

    @Test
    void respingeFacturaFaraLinii() {
        FacturaRequest request = request(List.of());

        ResponseStatusException exceptie = assertThrows(ResponseStatusException.class,
                () -> service.salveazaFactura(request));

        assertEquals(400, exceptie.getStatusCode().value());
        verifyNoInteractions(facturi, comenzi);
    }

    @Test
    void respingeFacturaDuplicata() {
        when(facturi.findBySeriaAndNumar("AB", "10"))
                .thenReturn(Optional.of(new Factura()));

        ResponseStatusException exceptie = assertThrows(ResponseStatusException.class,
                () -> service.salveazaFactura(requestCuSeria("AB", "10")));

        assertEquals(409, exceptie.getStatusCode().value());
        verifyNoInteractions(comenzi);
    }

    @Test
    void respingeLinieCuCantitateInvalida() {
        Comanda comanda = new Comanda();
        comanda.setId(7L);
        when(comenzi.findById(7L)).thenReturn(Optional.of(comanda));
        when(facturi.findBySeriaAndNumar("REST", "1")).thenReturn(Optional.empty());

        FacturaRequest request = request(List.of(
                new FacturaRequest.Linie("Apa", BigDecimal.ZERO, BigDecimal.ONE,
                        BigDecimal.ZERO, null)
        ));

        ResponseStatusException exceptie = assertThrows(ResponseStatusException.class,
                () -> service.salveazaFactura(request));

        assertEquals(400, exceptie.getStatusCode().value());
        verify(facturi, never()).save(any());
    }

    @Test
    void respingeComandaInexistenta() {
        when(facturi.findBySeriaAndNumar("REST", "1")).thenReturn(Optional.empty());
        when(comenzi.findById(7L)).thenReturn(Optional.empty());

        ResponseStatusException exceptie = assertThrows(ResponseStatusException.class,
                () -> service.salveazaFactura(request(List.of(
                        new FacturaRequest.Linie("Apa", BigDecimal.ONE, BigDecimal.ONE,
                                BigDecimal.ZERO, null)
                ))));

        assertEquals(404, exceptie.getStatusCode().value());
        verify(facturi, never()).save(any());
    }

    @Test
    void gasesteDupaIdIntoarceNullCandFacturaNuExista() {
        when(facturi.findCuLiniiById(99L)).thenReturn(Optional.empty());

        assertNull(service.gasesteDupaId(99L));
    }

    private FacturaRequest request(List<FacturaRequest.Linie> linii) {
        return new FacturaRequest(7L, null, " 1 ", LocalDateTime.now(),
                "RO123", "Bar", "Adresa", null, null, null, null, linii);
    }

    private FacturaRequest requestCuSeria(String seria, String numar) {
        return new FacturaRequest(7L, seria, numar, null,
                null, null, null, null, null, null, null,
                List.of(new FacturaRequest.Linie("Apa", BigDecimal.ONE,
                        BigDecimal.ONE, BigDecimal.ZERO, null)));
    }
}
