package com.duoc.pasteleria.producto.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.duoc.pasteleria.producto.dto.ProductoRequest;
import com.duoc.pasteleria.producto.dto.ProductoResponse;
import com.duoc.pasteleria.producto.exception.BadRequestException;
import com.duoc.pasteleria.producto.exception.ConflictException;
import com.duoc.pasteleria.producto.exception.NotFoundException;
import com.duoc.pasteleria.producto.model.Producto;
import com.duoc.pasteleria.producto.repository.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoService service;

    private ProductoRequest request(Boolean oferta, Integer precioOferta) {
        return new ProductoRequest("TC001", "Torta Cuadrada", "Rica", 1L, 45000, 10, null, oferta,
                precioOferta, null);
    }

    private Producto productoConStock(int stock) {
        return Producto.builder().id(1L).codigo("TC001").nombre("Torta").categoriaId(1L).precio(45000)
                .stock(stock).stockCritico(5).oferta(false).activo(true).build();
    }

    @Test
    void crear_usaValoresPorDefecto() {
        when(repository.existsByCodigoIgnoreCase("TC001")).thenReturn(false);
        when(repository.save(any(Producto.class))).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        ProductoResponse r = service.crear(request(null, null));

        assertEquals(1L, r.id());
        assertEquals(5, r.stockCritico());
        assertFalse(r.oferta());
        assertNull(r.precioOferta());
        assertTrue(r.activo());
    }

    @Test
    void crear_conOfertaValida_guardaElPrecioDeOferta() {
        when(repository.existsByCodigoIgnoreCase("TC001")).thenReturn(false);
        when(repository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponse r = service.crear(request(true, 40000));

        assertTrue(r.oferta());
        assertEquals(40000, r.precioOferta());
    }

    @Test
    void crear_ofertaSinPrecioDeOferta_lanzaBadRequest() {
        assertThrows(BadRequestException.class, () -> service.crear(request(true, null)));
        verify(repository, never()).save(any());
    }

    @Test
    void crear_ofertaConPrecioMayorAlNormal_lanzaBadRequest() {
        assertThrows(BadRequestException.class, () -> service.crear(request(true, 50000)));
    }

    @Test
    void crear_conCodigoRepetido_lanzaConflicto() {
        when(repository.existsByCodigoIgnoreCase("TC001")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.crear(request(false, null)));
        verify(repository, never()).save(any());
    }

    @Test
    void obtener_siNoExiste_lanzaNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.obtener(99L));
    }

    @Test
    void descontarStock_conStockSuficiente_retornaElProducto() {
        when(repository.findById(1L)).thenReturn(Optional.of(productoConStock(7)));
        when(repository.descontarStock(1L, 3)).thenReturn(1);

        ProductoResponse r = service.descontarStock(1L, 3);

        assertEquals(1L, r.id());
        verify(repository).descontarStock(1L, 3);
    }

    @Test
    void descontarStock_sinStockSuficiente_lanzaConflicto() {
        when(repository.findById(1L)).thenReturn(Optional.of(productoConStock(2)));
        when(repository.descontarStock(1L, 5)).thenReturn(0);

        assertThrows(ConflictException.class, () -> service.descontarStock(1L, 5));
    }

    @Test
    void descontarStock_productoInexistente_lanzaNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.descontarStock(99L, 1));
        verify(repository, never()).descontarStock(any(), any());
    }

    @Test
    void reponerStock_actualizaElStock() {
        when(repository.findById(1L)).thenReturn(Optional.of(productoConStock(10)));
        when(repository.reponerStock(1L, 4)).thenReturn(1);

        service.reponerStock(1L, 4);

        verify(repository).reponerStock(1L, 4);
    }

    @Test
    void eliminar_conBoletasAsociadas_lanzaConflicto() {
        when(repository.findById(1L)).thenReturn(Optional.of(productoConStock(10)));
        doThrow(new DataIntegrityViolationException("fk")).when(repository).flush();

        assertThrows(ConflictException.class, () -> service.eliminar(1L));
    }
}
