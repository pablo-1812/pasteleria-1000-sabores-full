package com.duoc.pasteleria.detalleboleta.service;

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
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DetalleBoletaService {

    private static final String REFERENCIA_INVALIDA = "La boleta o el producto indicado no existe";

    private final DetalleBoletaRepository repository;

    @Transactional(readOnly = true)
    public List<DetalleBoletaResponse> listar() {
        return repository.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DetalleBoletaResponse obtener(Long id) {
        return toResponse(buscar(id));
    }

    @Transactional
    public DetalleBoletaResponse crear(DetalleBoletaRequest request) {
        DetalleBoleta detalle = construir(request.boletaId(), request.productoId(), request.cantidad(),
                request.precioUnitario());
        return toResponse(guardar(detalle));
    }

    @Transactional
    public DetalleBoletaResponse actualizar(Long id, DetalleBoletaRequest request) {
        DetalleBoleta detalle = buscar(id);
        detalle.setBoletaId(request.boletaId());
        detalle.setProductoId(request.productoId());
        detalle.setCantidad(request.cantidad());
        detalle.setPrecioUnitario(request.precioUnitario());
        detalle.setSubtotal(calcularSubtotal(request.cantidad(), request.precioUnitario()));
        return toResponse(guardar(detalle));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    @Transactional
    public List<DetalleBoletaResponse> crearLote(DetalleLoteRequest request) {
        List<DetalleBoleta> detalles = request.items().stream()
                .map(i -> construir(request.boletaId(), i.productoId(), i.cantidad(), i.precioUnitario()))
                .toList();
        try {
            return repository.saveAllAndFlush(detalles).stream().map(this::toResponse).toList();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(REFERENCIA_INVALIDA);
        }
    }

    @Transactional(readOnly = true)
    public List<DetalleBoletaResponse> listarPorBoleta(Long boletaId) {
        return repository.findByBoletaIdOrderByIdAsc(boletaId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public void eliminarPorBoleta(Long boletaId) {
        repository.borrarPorBoletaId(boletaId);
    }

    private DetalleBoleta construir(Long boletaId, Long productoId, Integer cantidad, Integer precioUnitario) {
        return DetalleBoleta.builder()
                .boletaId(boletaId)
                .productoId(productoId)
                .cantidad(cantidad)
                .precioUnitario(precioUnitario)
                .subtotal(calcularSubtotal(cantidad, precioUnitario))
                .build();
    }

    private Integer calcularSubtotal(int cantidad, int precioUnitario) {
        try {
            return Math.multiplyExact(cantidad, precioUnitario);
        } catch (ArithmeticException e) {
            throw new BadRequestException("El subtotal excede el máximo permitido");
        }
    }

    private DetalleBoleta guardar(DetalleBoleta detalle) {
        try {
            return repository.saveAndFlush(detalle);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(REFERENCIA_INVALIDA);
        }
    }

    private DetalleBoleta buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Detalle de boleta no encontrado: " + id));
    }

    private DetalleBoletaResponse toResponse(DetalleBoleta d) {
        return new DetalleBoletaResponse(d.getId(), d.getBoletaId(), d.getProductoId(), d.getCantidad(),
                d.getPrecioUnitario(), d.getSubtotal());
    }
}
