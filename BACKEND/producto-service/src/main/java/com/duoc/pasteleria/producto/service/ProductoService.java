package com.duoc.pasteleria.producto.service;

import com.duoc.pasteleria.producto.dto.ProductoRequest;
import com.duoc.pasteleria.producto.dto.ProductoResponse;
import com.duoc.pasteleria.producto.exception.BadRequestException;
import com.duoc.pasteleria.producto.exception.ConflictException;
import com.duoc.pasteleria.producto.exception.NotFoundException;
import com.duoc.pasteleria.producto.model.Producto;
import com.duoc.pasteleria.producto.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private static final int STOCK_CRITICO_POR_DEFECTO = 5;

    private final ProductoRepository repository;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long categoriaId) {
        List<Producto> productos = (categoriaId == null)
                ? repository.findAll(Sort.by("id"))
                : repository.findByCategoriaIdOrderByIdAsc(categoriaId);
        return productos.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        validarOferta(request);
        String codigo = request.codigo().trim();
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw new ConflictException("Ya existe un producto con el código " + codigo);
        }
        Producto producto = new Producto();
        aplicar(producto, request, codigo);
        return toResponse(repository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        validarOferta(request);
        String codigo = request.codigo().trim();
        if (repository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new ConflictException("Ya existe otro producto con el código " + codigo);
        }
        aplicar(producto, request, codigo);
        return toResponse(repository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        try {
            repository.delete(producto);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("No se puede eliminar el producto porque aparece en boletas");
        }
    }

    /** Uso interno (boleta-service): descuenta stock solo si alcanza. */
    @Transactional
    public ProductoResponse descontarStock(Long id, Integer cantidad) {
        buscar(id);
        int filas = repository.descontarStock(id, cantidad);
        if (filas == 0) {
            throw new ConflictException("Stock insuficiente para el producto " + id);
        }
        return toResponse(buscar(id));
    }

    /** Uso interno (boleta-service): devuelve stock al compensar una compra fallida. */
    @Transactional
    public ProductoResponse reponerStock(Long id, Integer cantidad) {
        buscar(id);
        repository.reponerStock(id, cantidad);
        return toResponse(buscar(id));
    }

    private void validarOferta(ProductoRequest r) {
        if (Boolean.TRUE.equals(r.oferta())) {
            if (r.precioOferta() == null) {
                throw new BadRequestException("Debe indicar el precio de oferta");
            }
            if (r.precioOferta() >= r.precio()) {
                throw new BadRequestException("El precio de oferta debe ser menor al precio normal");
            }
        }
    }

    private void aplicar(Producto p, ProductoRequest r, String codigo) {
        boolean oferta = Boolean.TRUE.equals(r.oferta());
        p.setCodigo(codigo);
        p.setNombre(r.nombre().trim());
        p.setDescripcion(r.descripcion());
        p.setCategoriaId(r.categoriaId());
        p.setPrecio(r.precio());
        p.setStock(r.stock());
        p.setStockCritico(r.stockCritico() != null ? r.stockCritico() : STOCK_CRITICO_POR_DEFECTO);
        p.setOferta(oferta);
        p.setPrecioOferta(oferta ? r.precioOferta() : null);
        p.setActivo(r.activo() != null ? r.activo() : Boolean.TRUE);
    }

    private Producto buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + id));
    }

    private ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(),
                p.getCategoriaId(), p.getPrecio(), p.getStock(), p.getStockCritico(), p.getOferta(),
                p.getPrecioOferta(), p.getActivo());
    }
}
