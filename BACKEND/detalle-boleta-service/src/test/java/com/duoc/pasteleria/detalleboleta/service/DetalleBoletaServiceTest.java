package com.duoc.pasteleria.detalleboleta.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.duoc.pasteleria.detalleboleta.dto.DetalleBoletaRequest;
import com.duoc.pasteleria.detalleboleta.dto.DetalleBoletaResponse;
import com.duoc.pasteleria.detalleboleta.dto.DetalleItemRequest;
import com.duoc.pasteleria.detalleboleta.dto.DetalleLoteRequest;
import com.duoc.pasteleria.detalleboleta.exception.BadRequestException;
import com.duoc.pasteleria.detalleboleta.exception.ConflictException;
import com.duoc.pasteleria.detalleboleta.exception.NotFoundException;
import com.duoc.pasteleria.detalleboleta.model.DetalleBoleta;
import com.duoc.pasteleria.detalleboleta.repository.DetalleBoletaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class DetalleBoletaServiceTest {

    @Mock
    private DetalleBoletaRepository repository;

    @InjectMocks
    private DetalleBoletaService service;

    @Test
    void crear_calculaElSubtotalEnElServidor() {
        when(repository.saveAndFlush(any(DetalleBoleta.class))).thenAnswer(inv -> inv.getArgument(0));

        DetalleBoletaResponse r = service.crear(new DetalleBoletaRequest(1L, 7L, 2, 5000));

        assertEquals(10000, r.subtotal());
        assertEquals(5000, r.precioUnitario());
        assertEquals(1L, r.boletaId());
    }

    @Test
    void crear_conBoletaOProductoInexistente_lanzaConflicto() {
        when(repository.saveAndFlush(any(DetalleBoleta.class))).thenThrow(new DataIntegrityViolationException("fk"));

        assertThrows(ConflictException.class, () -> service.crear(new DetalleBoletaRequest(99L, 7L, 1, 1000)));
    }

    @Test
    void crear_conSubtotalQueDesborda_lanzaBadRequestYNoGuarda() {
        assertThrows(BadRequestException.class,
                () -> service.crear(new DetalleBoletaRequest(1L, 7L, Integer.MAX_VALUE, 2)));

        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void crearLote_guardaTodosLosDetallesConSusSubtotales() {
        when(repository.saveAllAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
        DetalleLoteRequest lote = new DetalleLoteRequest(5L, List.of(
                new DetalleItemRequest(1L, 2, 45000),
                new DetalleItemRequest(2L, 3, 5000)));

        List<DetalleBoletaResponse> r = service.crearLote(lote);

        assertEquals(2, r.size());
        assertEquals(90000, r.get(0).subtotal());
        assertEquals(15000, r.get(1).subtotal());
        assertEquals(5L, r.get(1).boletaId());
    }

    @Test
    void crearLote_siFallaLaBaseDeDatos_lanzaConflicto() {
        when(repository.saveAllAndFlush(any())).thenThrow(new DataIntegrityViolationException("fk"));
        DetalleLoteRequest lote = new DetalleLoteRequest(5L, List.of(new DetalleItemRequest(1L, 1, 1000)));

        assertThrows(ConflictException.class, () -> service.crearLote(lote));
    }

    @Test
    void obtener_siNoExiste_lanzaNotFound() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.obtener(42L));
    }

    @Test
    void actualizar_recalculaElSubtotal() {
        DetalleBoleta existente = DetalleBoleta.builder().id(3L).boletaId(1L).productoId(7L).cantidad(1)
                .precioUnitario(1000).subtotal(1000).build();
        when(repository.findById(3L)).thenReturn(Optional.of(existente));
        when(repository.saveAndFlush(any(DetalleBoleta.class))).thenAnswer(inv -> inv.getArgument(0));

        DetalleBoletaResponse r = service.actualizar(3L, new DetalleBoletaRequest(1L, 7L, 4, 2500));

        assertEquals(10000, r.subtotal());
        assertEquals(4, r.cantidad());
    }

    @Test
    void eliminar_borraElDetalleExistente() {
        DetalleBoleta existente = DetalleBoleta.builder().id(3L).build();
        when(repository.findById(3L)).thenReturn(Optional.of(existente));

        service.eliminar(3L);

        verify(repository).delete(existente);
    }

    @Test
    void eliminarPorBoleta_delegaEnElRepositorio() {
        service.eliminarPorBoleta(9L);

        verify(repository).borrarPorBoletaId(9L);
    }
}
