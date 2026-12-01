package com.duoc.pasteleria.boleta.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.duoc.pasteleria.boleta.client.DetalleBoletaClient;
import com.duoc.pasteleria.boleta.client.ProductoClient;
import com.duoc.pasteleria.boleta.dto.BoletaResponse;
import com.duoc.pasteleria.boleta.dto.BoletaResumenResponse;
import com.duoc.pasteleria.boleta.dto.CompraItemRequest;
import com.duoc.pasteleria.boleta.dto.CompraRequest;
import com.duoc.pasteleria.boleta.dto.DetalleBoletaResponse;
import com.duoc.pasteleria.boleta.dto.DetalleItemRequest;
import com.duoc.pasteleria.boleta.dto.ProductoRemotoResponse;
import com.duoc.pasteleria.boleta.exception.ConflictException;
import com.duoc.pasteleria.boleta.exception.ForbiddenException;
import com.duoc.pasteleria.boleta.exception.NotFoundException;
import com.duoc.pasteleria.boleta.exception.ServicioNoDisponibleException;
import com.duoc.pasteleria.boleta.model.Boleta;
import com.duoc.pasteleria.boleta.repository.BoletaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    private static final Long USUARIO = 7L;

    @Mock
    private BoletaRepository repository;

    @Mock
    private ProductoClient productoClient;

    @Mock
    private DetalleBoletaClient detalleClient;

    @InjectMocks
    private BoletaService service;

    private ProductoRemotoResponse producto(long id, int precio, int stock, boolean activo) {
        return new ProductoRemotoResponse(id, "Producto " + id, precio, stock, false, null, activo);
    }

    private CompraRequest compra(CompraItemRequest... items) {
        return new CompraRequest(List.of(items));
    }

    private void guardarAsignandoId() {
        when(repository.save(any(Boleta.class))).thenAnswer(inv -> {
            Boleta b = inv.getArgument(0);
            if (b.getId() == null) {
                b.setId(10L);
            }
            return b;
        });
    }

    private Boleta boleta(long id, long usuarioId) {
        return Boleta.builder().id(id).usuarioId(usuarioId).fecha(LocalDateTime.now()).total(1000)
                .estado("PAGADA").build();
    }

    @Test
    void comprar_calculaElTotalEnElServidorConLosPreciosDelProducto() {
        when(productoClient.obtener(1L)).thenReturn(producto(1L, 45000, 10, true));
        when(productoClient.obtener(2L)).thenReturn(producto(2L, 5000, 5, true));
        guardarAsignandoId();
        when(detalleClient.crear(eq(10L), anyList())).thenReturn(List.of(
                new DetalleBoletaResponse(1L, 10L, 1L, 2, 45000, 90000),
                new DetalleBoletaResponse(2L, 10L, 2L, 1, 5000, 5000)));

        BoletaResponse r = service.comprar(compra(new CompraItemRequest(1L, 2), new CompraItemRequest(2L, 1)), USUARIO);

        assertEquals(95000, r.total());
        assertEquals("PAGADA", r.estado());
        assertEquals(USUARIO, r.usuarioId());
        assertEquals(2, r.detalles().size());
        verify(productoClient).descontar(1L, 2);
        verify(productoClient).descontar(2L, 1);
    }

    @Test
    void comprar_usaElPrecioDeOfertaCuandoElProductoEstaEnOferta() {
        when(productoClient.obtener(1L)).thenReturn(
                new ProductoRemotoResponse(1L, "Tiramisú", 5500, 10, true, 4500, true));
        guardarAsignandoId();
        when(detalleClient.crear(eq(10L), anyList())).thenReturn(List.of());

        BoletaResponse r = service.comprar(compra(new CompraItemRequest(1L, 2)), USUARIO);

        assertEquals(9000, r.total());
        ArgumentCaptor<List<DetalleItemRequest>> captor = ArgumentCaptor.forClass(List.class);
        verify(detalleClient).crear(eq(10L), captor.capture());
        assertEquals(4500, captor.getValue().get(0).precioUnitario());
    }

    @Test
    void comprar_consolidaLosProductosRepetidos() {
        when(productoClient.obtener(1L)).thenReturn(producto(1L, 1000, 10, true));
        guardarAsignandoId();
        when(detalleClient.crear(eq(10L), anyList())).thenReturn(List.of());

        BoletaResponse r = service.comprar(compra(new CompraItemRequest(1L, 2), new CompraItemRequest(1L, 3)), USUARIO);

        assertEquals(5000, r.total());
        verify(productoClient, times(1)).obtener(1L);
        verify(productoClient).descontar(1L, 5);
    }

    @Test
    void comprar_productoInactivo_lanzaConflictoYNoGuardaNada() {
        when(productoClient.obtener(1L)).thenReturn(producto(1L, 1000, 10, false));

        assertThrows(ConflictException.class, () -> service.comprar(compra(new CompraItemRequest(1L, 1)), USUARIO));

        verify(repository, never()).save(any());
        verify(productoClient, never()).descontar(anyLong(), anyInt());
    }

    @Test
    void comprar_stockInsuficiente_lanzaConflictoYNoGuardaNada() {
        when(productoClient.obtener(1L)).thenReturn(producto(1L, 1000, 2, true));

        assertThrows(ConflictException.class, () -> service.comprar(compra(new CompraItemRequest(1L, 3)), USUARIO));

        verify(repository, never()).save(any());
        verify(productoClient, never()).descontar(anyLong(), anyInt());
        verify(detalleClient, never()).crear(anyLong(), anyList());
    }

    @Test
    void comprar_siFallaGuardarLosDetalles_reponeElStockYAnulaLaBoleta() {
        when(productoClient.obtener(1L)).thenReturn(producto(1L, 1000, 10, true));
        when(productoClient.obtener(2L)).thenReturn(producto(2L, 2000, 10, true));
        guardarAsignandoId();
        when(detalleClient.crear(eq(10L), anyList())).thenThrow(new ServicioNoDisponibleException("caído"));

        assertThrows(ServicioNoDisponibleException.class,
                () -> service.comprar(compra(new CompraItemRequest(1L, 2), new CompraItemRequest(2L, 1)), USUARIO));

        verify(productoClient).reponer(1L, 2);
        verify(productoClient).reponer(2L, 1);
        verify(detalleClient).eliminarPorBoleta(10L);
        ArgumentCaptor<Boleta> captor = ArgumentCaptor.forClass(Boleta.class);
        verify(repository, times(2)).save(captor.capture());
        assertEquals("ANULADA", captor.getValue().getEstado());
    }

    @Test
    void comprar_siFallaElDescuentoDelSegundoProducto_reponeSoloElPrimero() {
        when(productoClient.obtener(1L)).thenReturn(producto(1L, 1000, 10, true));
        when(productoClient.obtener(2L)).thenReturn(producto(2L, 2000, 10, true));
        guardarAsignandoId();
        doThrow(new ConflictException("Stock insuficiente")).when(productoClient).descontar(2L, 1);

        assertThrows(ConflictException.class,
                () -> service.comprar(compra(new CompraItemRequest(1L, 2), new CompraItemRequest(2L, 1)), USUARIO));

        verify(productoClient).reponer(1L, 2);
        verify(productoClient, never()).reponer(eq(2L), anyInt());
        verify(detalleClient, never()).crear(anyLong(), anyList());
        ArgumentCaptor<Boleta> captor = ArgumentCaptor.forClass(Boleta.class);
        verify(repository, times(2)).save(captor.capture());
        assertEquals("ANULADA", captor.getValue().getEstado());
    }

    @Test
    void comprar_siFallaLaReposicion_igualAnulaLaBoletaYPropagaElErrorOriginal() {
        when(productoClient.obtener(1L)).thenReturn(producto(1L, 1000, 10, true));
        guardarAsignandoId();
        when(detalleClient.crear(eq(10L), anyList())).thenThrow(new ConflictException("sin detalles"));
        doThrow(new ServicioNoDisponibleException("caído")).when(productoClient).reponer(1L, 1);

        assertThrows(ConflictException.class, () -> service.comprar(compra(new CompraItemRequest(1L, 1)), USUARIO));

        ArgumentCaptor<Boleta> captor = ArgumentCaptor.forClass(Boleta.class);
        verify(repository, times(2)).save(captor.capture());
        assertEquals("ANULADA", captor.getValue().getEstado());
    }

    @Test
    void obtener_clienteConBoletaAjena_lanzaForbidden() {
        when(repository.findById(5L)).thenReturn(Optional.of(boleta(5L, 99L)));

        assertThrows(ForbiddenException.class, () -> service.obtener(5L, USUARIO, "CLIENTE"));

        verify(detalleClient, never()).listarPorBoleta(anyLong());
    }

    @Test
    void obtener_clienteConSuBoleta_incluyeLosDetalles() {
        when(repository.findById(5L)).thenReturn(Optional.of(boleta(5L, USUARIO)));
        when(detalleClient.listarPorBoleta(5L)).thenReturn(List.of(new DetalleBoletaResponse(1L, 5L, 1L, 1, 1000, 1000)));

        BoletaResponse r = service.obtener(5L, USUARIO, "CLIENTE");

        assertEquals(1, r.detalles().size());
    }

    @Test
    void obtener_vendedorPuedeVerBoletasDeCualquierUsuario() {
        when(repository.findById(5L)).thenReturn(Optional.of(boleta(5L, 99L)));
        when(detalleClient.listarPorBoleta(5L)).thenReturn(List.of());

        BoletaResponse r = service.obtener(5L, USUARIO, "VENDEDOR");

        assertEquals(99L, r.usuarioId());
    }

    @Test
    void obtener_inexistente_lanzaNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.obtener(99L, USUARIO, "ADMIN"));
    }

    @Test
    void listarDeUsuario_devuelveSoloLasBoletasDelUsuario() {
        when(repository.findByUsuarioIdOrderByIdDesc(USUARIO)).thenReturn(List.of(boleta(5L, USUARIO)));

        List<BoletaResumenResponse> r = service.listarDeUsuario(USUARIO);

        assertEquals(1, r.size());
        assertEquals(USUARIO, r.get(0).usuarioId());
    }

    @Test
    void cambiarEstado_actualizaLaBoleta() {
        when(repository.findById(5L)).thenReturn(Optional.of(boleta(5L, USUARIO)));
        when(repository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResumenResponse r = service.cambiarEstado(5L, "ANULADA");

        assertEquals("ANULADA", r.estado());
    }

    @Test
    void eliminar_borraLosDetallesYLaBoleta() {
        Boleta existente = boleta(5L, USUARIO);
        when(repository.findById(5L)).thenReturn(Optional.of(existente));

        service.eliminar(5L);

        verify(detalleClient).eliminarPorBoleta(5L);
        verify(repository).delete(existente);
    }

    @Test
    void eliminar_siNoSePuedenBorrarLosDetalles_noBorraLaBoleta() {
        when(repository.findById(5L)).thenReturn(Optional.of(boleta(5L, USUARIO)));
        doThrow(new ServicioNoDisponibleException("caído")).when(detalleClient).eliminarPorBoleta(5L);

        assertThrows(ServicioNoDisponibleException.class, () -> service.eliminar(5L));

        verify(repository, never()).delete(any());
    }
}
