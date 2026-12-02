package com.duoc.pasteleria.services;

import com.duoc.pasteleria.exception.BadRequestException;
import com.duoc.pasteleria.exception.ConflictException;
import com.duoc.pasteleria.exception.ForbiddenException;
import com.duoc.pasteleria.exception.NotFoundException;
import com.duoc.pasteleria.exception.UnauthorizedException;
import com.duoc.pasteleria.models.dto.BoletaResponse;
import com.duoc.pasteleria.models.dto.BoletaResumenResponse;
import com.duoc.pasteleria.models.dto.CompraItemRequest;
import com.duoc.pasteleria.models.dto.CompraRequest;
import com.duoc.pasteleria.models.entities.Boleta;
import com.duoc.pasteleria.models.entities.Cupon;
import com.duoc.pasteleria.models.entities.DetalleBoleta;
import com.duoc.pasteleria.models.entities.EstadoBoleta;
import com.duoc.pasteleria.models.entities.Producto;
import com.duoc.pasteleria.models.entities.Rol;
import com.duoc.pasteleria.repository.BoletaRepository;
import com.duoc.pasteleria.repository.ProductoRepository;
import com.duoc.pasteleria.repository.UsuarioRepository;
import com.duoc.pasteleria.security.AuthUser;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de compra. Todo ocurre en UNA transacción:
 * si un producto no tiene stock, no se descuenta nada ni se crea la boleta (rollback completo).
 */
@Service
@RequiredArgsConstructor
public class BoletaService {

    private final BoletaRepository repository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    /** Una línea del carrito ya validada: producto + mensaje + cantidad + precio del servidor. */
    private record LineaCompra(Long productoId, String mensaje, int cantidad, int precioUnitario) {
    }

    @Transactional
    public BoletaResponse comprar(CompraRequest request, Long usuarioId) {
        if (usuarioId == null || !usuarioRepository.existsById(usuarioId)) {
            throw new UnauthorizedException("El usuario del token ya no existe");
        }
        Cupon cupon = null;
        if (request.cupon() != null && !request.cupon().isBlank()) {
            cupon = Cupon.buscar(request.cupon())
                    .orElseThrow(() -> new BadRequestException("El cupón ingresado no es válido"));
        }

        // 1. Agrupar: mismo producto + mismo mensaje = una sola línea; y sumar la cantidad total por producto
        Map<String, LineaCompra> lineasPorClave = new LinkedHashMap<>();
        Map<Long, Integer> cantidadPorProducto = new LinkedHashMap<>();
        for (CompraItemRequest item : request.items()) {
            String mensaje = limpiarMensaje(item.mensaje());
            String clave = item.productoId() + "|" + (mensaje == null ? "" : mensaje);
            lineasPorClave.merge(clave, new LineaCompra(item.productoId(), mensaje, item.cantidad(), 0),
                    (a, b) -> new LineaCompra(a.productoId(), a.mensaje(), sumar(a.cantidad(), b.cantidad()), 0));
            cantidadPorProducto.merge(item.productoId(), item.cantidad(), this::sumar);
        }

        // 2. Validar productos y tomar el precio desde la BD (el frontend no manda precios)
        Map<Long, Integer> precioPorProducto = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> entrada : cantidadPorProducto.entrySet()) {
            Long productoId = entrada.getKey();
            Producto producto = productoRepository.findById(productoId)
                    .orElseThrow(() -> new BadRequestException("El producto " + productoId + " no existe"));
            validarDisponibilidad(producto, entrada.getValue());
            precioPorProducto.put(productoId, producto.precioVigente());
        }

        // 3. Descontar stock de forma atómica (si otro cliente compró antes y no alcanza -> 409 y rollback)
        for (Map.Entry<Long, Integer> entrada : cantidadPorProducto.entrySet()) {
            if (productoRepository.descontarStock(entrada.getKey(), entrada.getValue()) == 0) {
                throw new ConflictException("Stock insuficiente para el producto " + entrada.getKey());
            }
        }

        // 4. Crear la boleta con sus detalles (se guardan juntos por el cascade)
        Boleta boleta = Boleta.builder()
                .usuario(usuarioRepository.getReferenceById(usuarioId))
                .fecha(LocalDateTime.now())
                .cupon(cupon == null ? null : cupon.name())
                .estado(EstadoBoleta.PAGADA.name())
                .build();
        for (LineaCompra linea : lineasPorClave.values()) {
            int precio = precioPorProducto.get(linea.productoId());
            boleta.agregarDetalle(DetalleBoleta.builder()
                    .producto(productoRepository.getReferenceById(linea.productoId()))
                    .cantidad(linea.cantidad())
                    .precioUnitario(precio)
                    .subtotal(multiplicar(precio, linea.cantidad()))
                    .mensaje(linea.mensaje())
                    .build());
        }
        boleta.recalcularTotal();
        return Mapper.boleta(repository.saveAndFlush(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResumenResponse> listarTodas() {
        return repository.findAllByOrderByIdDesc().stream().map(Mapper::boletaResumen).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResumenResponse> listarDeUsuario(Long usuarioId) {
        return repository.findByUsuarioIdOrderByIdDesc(usuarioId).stream().map(Mapper::boletaResumen).toList();
    }

    /** ADMIN y VENDEDOR ven cualquier boleta; CLIENTE solo las suyas (si no, 403). */
    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id, AuthUser actual) {
        Boleta boleta = buscar(id);
        if (Rol.CLIENTE.name().equals(actual.rol()) && !boleta.getUsuario().getId().equals(actual.id())) {
            throw new ForbiddenException("No tienes permisos para ver esta boleta");
        }
        return Mapper.boleta(boleta);
    }

    @Transactional
    public BoletaResumenResponse cambiarEstado(Long id, String estado) {
        Boleta boleta = buscar(id);
        boleta.setEstado(estado);
        return Mapper.boletaResumen(repository.save(boleta));
    }

    /** Borra la boleta y, por cascade, sus detalles. */
    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    Boleta buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Boleta no encontrada: " + id));
    }

    private void validarDisponibilidad(Producto producto, int cantidad) {
        if (!Boolean.TRUE.equals(producto.getActivo())) {
            throw new ConflictException("El producto " + producto.getNombre() + " no está disponible");
        }
        if (producto.getStock() < cantidad) {
            throw new ConflictException("Stock insuficiente para " + producto.getNombre()
                    + ": disponible " + producto.getStock() + ", solicitado " + cantidad);
        }
    }

    static int multiplicar(int a, int b) {
        try {
            return Math.multiplyExact(a, b);
        } catch (ArithmeticException e) {
            throw new BadRequestException("El total de la compra excede el máximo permitido");
        }
    }

    /** Mensaje sin espacios sobrantes; vacío se guarda como null. */
    static String limpiarMensaje(String mensaje) {
        return (mensaje == null || mensaje.isBlank()) ? null : mensaje.trim();
    }

    private int sumar(int a, int b) {
        try {
            return Math.addExact(a, b);
        } catch (ArithmeticException e) {
            throw new BadRequestException("La cantidad excede el máximo permitido");
        }
    }
}
