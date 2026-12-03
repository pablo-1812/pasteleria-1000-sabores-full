package com.duoc.pasteleria.models.dto;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Long categoriaId,
        String categoriaNombre,
        Integer precio,
        Integer stock,
        Integer stockCritico,
        Boolean oferta,
        Integer precioOferta,
        Boolean activo) {
}
