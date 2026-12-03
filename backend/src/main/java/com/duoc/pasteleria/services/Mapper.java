package com.duoc.pasteleria.services;

import com.duoc.pasteleria.models.dto.BoletaResponse;
import com.duoc.pasteleria.models.dto.BoletaResumenResponse;
import com.duoc.pasteleria.models.dto.CategoriaResponse;
import com.duoc.pasteleria.models.dto.DetalleBoletaResponse;
import com.duoc.pasteleria.models.dto.ProductoResponse;
import com.duoc.pasteleria.models.dto.UsuarioResponse;
import com.duoc.pasteleria.models.entities.Boleta;
import com.duoc.pasteleria.models.entities.Categoria;
import com.duoc.pasteleria.models.entities.DetalleBoleta;
import com.duoc.pasteleria.models.entities.Producto;
import com.duoc.pasteleria.models.entities.Usuario;

/** Convierte entidades a DTOs de respuesta (nunca se exponen las entidades directamente). */
final class Mapper {

    private Mapper() {
    }

    static UsuarioResponse usuario(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRut(), u.getNombre(), u.getApellido(), u.getEmail(),
                u.getRol(), u.getActivo(), u.getFechaCreacion());
    }

    static CategoriaResponse categoria(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion());
    }

    static ProductoResponse producto(Producto p) {
        return new ProductoResponse(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(),
                p.getCategoria().getId(), p.getCategoria().getNombre(), p.getPrecio(), p.getStock(),
                p.getStockCritico(), p.getOferta(), p.getPrecioOferta(), p.getActivo());
    }

    static DetalleBoletaResponse detalle(DetalleBoleta d) {
        return new DetalleBoletaResponse(d.getId(), d.getBoleta().getId(), d.getProducto().getId(),
                d.getProducto().getNombre(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal(),
                d.getMensaje());
    }

    static BoletaResumenResponse boletaResumen(Boleta b) {
        return new BoletaResumenResponse(b.getId(), b.getUsuario().getId(), b.getUsuario().getEmail(),
                nombreCompleto(b.getUsuario()), b.getFecha(), b.getSubtotal(), b.getDescuento(), b.getCupon(),
                b.getTotal(), b.getEstado());
    }

    static BoletaResponse boleta(Boleta b) {
        return new BoletaResponse(b.getId(), b.getUsuario().getId(), b.getUsuario().getEmail(),
                nombreCompleto(b.getUsuario()), b.getFecha(), b.getSubtotal(), b.getDescuento(), b.getCupon(),
                b.getTotal(), b.getEstado(), b.getDetalles().stream().map(Mapper::detalle).toList());
    }

    private static String nombreCompleto(Usuario u) {
        return u.getNombre() + " " + u.getApellido();
    }
}
