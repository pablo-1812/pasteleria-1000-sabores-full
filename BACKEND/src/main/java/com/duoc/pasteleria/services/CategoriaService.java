package com.duoc.pasteleria.services;

import com.duoc.pasteleria.exception.ConflictException;
import com.duoc.pasteleria.exception.NotFoundException;
import com.duoc.pasteleria.models.dto.CategoriaRequest;
import com.duoc.pasteleria.models.dto.CategoriaResponse;
import com.duoc.pasteleria.models.entities.Categoria;
import com.duoc.pasteleria.repository.CategoriaRepository;
import com.duoc.pasteleria.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository repository;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repository.findAll(Sort.by("id")).stream().map(Mapper::categoria).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) {
        return Mapper.categoria(buscar(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe una categoría con ese nombre");
        }
        Categoria categoria = Categoria.builder()
                .nombre(nombre)
                .descripcion(request.descripcion())
                .build();
        return Mapper.categoria(repository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscar(id);
        String nombre = request.nombre().trim();
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictException("Ya existe otra categoría con ese nombre");
        }
        categoria.setNombre(nombre);
        categoria.setDescripcion(request.descripcion());
        return Mapper.categoria(repository.save(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ConflictException("No se puede eliminar la categoría porque tiene productos asociados");
        }
        repository.delete(categoria);
    }

    Categoria buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoría no encontrada: " + id));
    }
}
