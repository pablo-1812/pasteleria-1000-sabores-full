package com.duoc.pasteleria.services;

import com.duoc.pasteleria.exception.BadRequestException;
import com.duoc.pasteleria.exception.NotFoundException;
import com.duoc.pasteleria.models.dto.DetalleBoletaRequest;
import com.duoc.pasteleria.models.dto.DetalleBoletaResponse;
import com.duoc.pasteleria.models.entities.Boleta;
import com.duoc.pasteleria.models.entities.DetalleBoleta;
import com.duoc.pasteleria.repository.DetalleBoletaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CRUD de detalles de boleta (uso administrativo).
 * Cada vez que se crea, edita o borra un detalle, se recalcula el total de su boleta.
 */
@Service
@RequiredArgsConstructor
public class DetalleBoletaService {

    private final DetalleBoletaRepository repository;
    private final BoletaService boletaService;
    private final ProductoService productoService;

    @Transactional(readOnly = true)
    public List<DetalleBoletaResponse> listar() {
        return repository.findAllByOrderByIdAsc().stream().map(Mapper::detalle).toList();
    }

    @Transactional(readOnly = true)
    public DetalleBoletaResponse obtener(Long id) {
        return Mapper.detalle(buscar(id));
    }

    @Transactional
    public DetalleBoletaResponse crear(DetalleBoletaRequest request) {
        Boleta boleta = boletaService.buscar(request.boletaId());
        DetalleBoleta detalle = new DetalleBoleta();
        aplicar(detalle, request);
        boleta.agregarDetalle(detalle);
        boleta.recalcularTotal();
        return Mapper.detalle(repository.saveAndFlush(detalle));
    }

    @Transactional
    public DetalleBoletaResponse actualizar(Long id, DetalleBoletaRequest request) {
        DetalleBoleta detalle = buscar(id);
        Boleta boleta = detalle.getBoleta();
        if (!boleta.getId().equals(request.boletaId())) {
            throw new BadRequestException("Un detalle no se puede mover a otra boleta");
        }
        aplicar(detalle, request);
        boleta.recalcularTotal();
        return Mapper.detalle(repository.saveAndFlush(detalle));
    }

    @Transactional
    public void eliminar(Long id) {
        DetalleBoleta detalle = buscar(id);
        Boleta boleta = detalle.getBoleta();
        boleta.getDetalles().remove(detalle); // orphanRemoval lo borra de la BD
        boleta.recalcularTotal();
    }

    private void aplicar(DetalleBoleta d, DetalleBoletaRequest r) {
        d.setProducto(productoService.buscar(r.productoId()));
        d.setCantidad(r.cantidad());
        d.setPrecioUnitario(r.precioUnitario());
        d.setSubtotal(BoletaService.multiplicar(r.precioUnitario(), r.cantidad()));
        d.setMensaje(BoletaService.limpiarMensaje(r.mensaje()));
    }

    private DetalleBoleta buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Detalle de boleta no encontrado: " + id));
    }
}
