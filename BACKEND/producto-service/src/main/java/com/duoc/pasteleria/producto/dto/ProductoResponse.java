package com.duoc.pasteleria.producto.dto;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Long categoriaId,
        Integer precio,
        Integer stock,
        Integer stockCritico,
        Boolean oferta,
        Integer precioOferta,
        Boolean activo) {
}
