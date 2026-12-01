package com.duoc.pasteleria.boleta.service;

import com.duoc.pasteleria.boleta.client.DetalleBoletaClient;
import com.duoc.pasteleria.boleta.client.ProductoClient;
import com.duoc.pasteleria.boleta.dto.BoletaResponse;
import com.duoc.pasteleria.boleta.dto.BoletaResumenResponse;
import com.duoc.pasteleria.boleta.dto.CompraItemRequest;
import com.duoc.pasteleria.boleta.dto.CompraRequest;
import com.duoc.pasteleria.boleta.dto.DetalleBoletaResponse;
import com.duoc.pasteleria.boleta.dto.DetalleItemRequest;
import com.duoc.pasteleria.boleta.dto.ProductoRemotoResponse;
import com.duoc.pasteleria.boleta.exception.BadRequestException;
import com.duoc.pasteleria.boleta.exception.ConflictException;
import com.duoc.pasteleria.boleta.exception.ForbiddenException;
import com.duoc.pasteleria.boleta.exception.NotFoundException;
import com.duoc.pasteleria.boleta.model.Boleta;
import com.duoc.pasteleria.boleta.model.EstadoBoleta;
import com.duoc.pasteleria.boleta.repository.BoletaRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class BoletaService {

    private static final String ROL_CLIENTE = "CLIENTE";

    private final BoletaRepository repository;
    private final ProductoClient productoClient;
    private final DetalleBoletaClient detalleClient;

    private record LineaCompra(Long productoId, Integer cantidad, Integer precioUnitario) {
    }

    public BoletaResponse comprar(CompraRequest request, Long usuarioId) {
        Map<Long, Integer> cantidades = consolidar(request.items());
        List<LineaCompra> lineas = new ArrayList<>();
        int total = 0;
        for (Map.Entry<Long, Integer> entrada : cantidades.entrySet()) {
            ProductoRemotoResponse producto = productoClient.obtener(entrada.getKey());
            validarDisponibilidad(producto, entrada.getValue());
            int precio = precioVigente(producto);
            total = sumar(total, multiplicar(precio, entrada.getValue()));
            lineas.add(new LineaCompra(entrada.getKey(), entrada.getValue(), precio));
        }

        Boleta boleta = repository.save(Boleta.builder()
                .usuarioId(usuarioId)
                .fecha(LocalDateTime.now())
                .total(total)
                .estado(EstadoBoleta.PAGADA.name())
                .build());

        List<LineaCompra> descontadas = new ArrayList<>();
        try {
            for (LineaCompra linea : lineas) {
                productoClient.descontar(linea.productoId(), linea.cantidad());
                descontadas.add(linea);
            }
            List<DetalleItemRequest> items = lineas.stream()
                    .map(l -> new DetalleItemRequest(l.productoId(), l.cantidad(), l.precioUnitario()))
                    .toList();
            List<DetalleBoletaResponse> detalles = detalleClient.crear(boleta.getId(), items);
            return toResponse(boleta, detalles);
        } catch (RuntimeException e) {
            compensar(boleta, descontadas);
            throw e;
        }
    }

    public List<BoletaResumenResponse> listarTodas() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream().map(this::toResumen).toList();
    }

    public List<BoletaResumenResponse> listarDeUsuario(Long usuarioId) {
        return repository.findByUsuarioIdOrderByIdDesc(usuarioId).stream().map(this::toResumen).toList();
    }

    public BoletaResponse obtener(Long id, Long usuarioId, String rol) {
        Boleta boleta = buscar(id);
        if (ROL_CLIENTE.equals(rol) && !boleta.getUsuarioId().equals(usuarioId)) {
            throw new ForbiddenException("No tiene permisos para ver esta boleta");
        }
        return toResponse(boleta, detalleClient.listarPorBoleta(id));
    }

    public BoletaResumenResponse cambiarEstado(Long id, String estado) {
        Boleta boleta = buscar(id);
        boleta.setEstado(estado);
        return toResumen(repository.save(boleta));
    }

    public void eliminar(Long id) {
        Boleta boleta = buscar(id);
        detalleClient.eliminarPorBoleta(id);
        try {
            repository.delete(boleta);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("No se puede eliminar la boleta porque tiene datos asociados");
        }
    }

    private void compensar(Boleta boleta, List<LineaCompra> descontadas) {
        for (LineaCompra linea : descontadas) {
            try {
                productoClient.reponer(linea.productoId(), linea.cantidad());
            } catch (RuntimeException e) {
                log.error("No se pudo reponer el stock del producto {}: {}", linea.productoId(), e.getMessage());
            }
        }
        try {
            detalleClient.eliminarPorBoleta(boleta.getId());
        } catch (RuntimeException e) {
            log.error("No se pudieron limpiar los detalles de la boleta {}: {}", boleta.getId(), e.getMessage());
        }
        boleta.setEstado(EstadoBoleta.ANULADA.name());
        repository.save(boleta);
    }

    private Map<Long, Integer> consolidar(List<CompraItemRequest> items) {
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (CompraItemRequest item : items) {
            cantidades.merge(item.productoId(), item.cantidad(), this::sumar);
        }
        return cantidades;
    }

    private void validarDisponibilidad(ProductoRemotoResponse producto, int cantidad) {
        if (!Boolean.TRUE.equals(producto.activo())) {
            throw new ConflictException("El producto " + producto.nombre() + " no está disponible");
        }
        if (producto.stock() < cantidad) {
            throw new ConflictException("Stock insuficiente para " + producto.nombre()
                    + ": disponible " + producto.stock() + ", solicitado " + cantidad);
        }
    }

    private int precioVigente(ProductoRemotoResponse producto) {
        if (Boolean.TRUE.equals(producto.oferta()) && producto.precioOferta() != null) {
            return producto.precioOferta();
        }
        return producto.precio();
    }

    private int multiplicar(int a, int b) {
        try {
            return Math.multiplyExact(a, b);
        } catch (ArithmeticException e) {
            throw new BadRequestException("El total de la compra excede el máximo permitido");
        }
    }

    private int sumar(int a, int b) {
        try {
            return Math.addExact(a, b);
        } catch (ArithmeticException e) {
            throw new BadRequestException("El total de la compra excede el máximo permitido");
        }
    }

    private Boleta buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Boleta no encontrada: " + id));
    }

    private BoletaResumenResponse toResumen(Boleta b) {
        return new BoletaResumenResponse(b.getId(), b.getUsuarioId(), b.getFecha(), b.getTotal(), b.getEstado());
    }

    private BoletaResponse toResponse(Boleta b, List<DetalleBoletaResponse> detalles) {
        return new BoletaResponse(b.getId(), b.getUsuarioId(), b.getFecha(), b.getTotal(), b.getEstado(), detalles);
    }
}
