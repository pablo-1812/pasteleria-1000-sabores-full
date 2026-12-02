package com.duoc.pasteleria.services;

import com.duoc.pasteleria.exception.BadRequestException;
import com.duoc.pasteleria.exception.ConflictException;
import com.duoc.pasteleria.exception.NotFoundException;
import com.duoc.pasteleria.models.dto.ProductoRequest;
import com.duoc.pasteleria.models.dto.ProductoResponse;
import com.duoc.pasteleria.models.entities.Producto;
import com.duoc.pasteleria.repository.DetalleBoletaRepository;
import com.duoc.pasteleria.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private static final int STOCK_CRITICO_POR_DEFECTO = 5;

    private final ProductoRepository repository;
    private final DetalleBoletaRepository detalleRepository;
    private final CategoriaService categoriaService;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(Long categoriaId) {
        List<Producto> productos = (categoriaId == null)
                ? repository.findAllByOrderByIdAsc()
                : repository.findByCategoriaIdOrderByIdAsc(categoriaId);
        return productos.stream().map(Mapper::producto).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return Mapper.producto(buscar(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        validarOferta(request);
        String codigo = request.codigo().trim().toUpperCase();
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw new ConflictException("Ya existe un producto con el código " + codigo);
        }
        Producto producto = new Producto();
        aplicar(producto, request, codigo);
        return Mapper.producto(repository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        validarOferta(request);
        String codigo = request.codigo().trim().toUpperCase();
        if (repository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new ConflictException("Ya existe otro producto con el código " + codigo);
        }
        aplicar(producto, request, codigo);
        return Mapper.producto(repository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        if (detalleRepository.existsByProductoId(id)) {
            throw new ConflictException("No se puede eliminar el producto porque aparece en boletas. Puedes desactivarlo");
        }
        repository.delete(producto);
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
        p.setCategoria(categoriaService.buscar(r.categoriaId())); // 404 si la categoría no existe
        p.setPrecio(r.precio());
        p.setStock(r.stock());
        p.setStockCritico(r.stockCritico() != null ? r.stockCritico() : STOCK_CRITICO_POR_DEFECTO);
        p.setOferta(oferta);
        p.setPrecioOferta(oferta ? r.precioOferta() : null);
        p.setActivo(r.activo() != null ? r.activo() : Boolean.TRUE);
    }

    Producto buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + id));
    }
}
