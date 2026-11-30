package com.duoc.pasteleria.categoria.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.duoc.pasteleria.categoria.dto.CategoriaRequest;
import com.duoc.pasteleria.categoria.dto.CategoriaResponse;
import com.duoc.pasteleria.categoria.exception.ConflictException;
import com.duoc.pasteleria.categoria.exception.NotFoundException;
import com.duoc.pasteleria.categoria.model.Categoria;
import com.duoc.pasteleria.categoria.repository.CategoriaRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository repository;

    @InjectMocks
    private CategoriaService service;

    @Test
    void crear_conNombreNuevo_guardaYRetornaLaCategoria() {
        when(repository.existsByNombreIgnoreCase("Vegana")).thenReturn(false);
        when(repository.save(any(Categoria.class))).thenAnswer(inv -> {
            Categoria c = inv.getArgument(0);
            c.setId(7L);
            return c;
        });

        CategoriaResponse r = service.crear(new CategoriaRequest("  Vegana ", "Sin origen animal"));

        assertEquals(7L, r.id());
        assertEquals("Vegana", r.nombre());
    }

    @Test
    void crear_conNombreRepetido_lanzaConflicto() {
        when(repository.existsByNombreIgnoreCase("Vegana")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.crear(new CategoriaRequest("Vegana", null)));
        verify(repository, never()).save(any());
    }

    @Test
    void obtener_siNoExiste_lanzaNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.obtener(99L));
    }

    @Test
    void actualizar_conNombreDeOtraCategoria_lanzaConflicto() {
        Categoria existente = Categoria.builder().id(1L).nombre("Postres").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByNombreIgnoreCaseAndIdNot("Vegana", 1L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.actualizar(1L, new CategoriaRequest("Vegana", null)));
    }

    @Test
    void eliminar_conProductosAsociados_lanzaConflicto() {
        Categoria existente = Categoria.builder().id(1L).nombre("Postres").build();
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        doThrow(new DataIntegrityViolationException("fk")).when(repository).flush();

        assertThrows(ConflictException.class, () -> service.eliminar(1L));
    }
}
