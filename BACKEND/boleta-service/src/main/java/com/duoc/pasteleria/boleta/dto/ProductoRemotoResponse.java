package com.duoc.pasteleria.boleta.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductoRemotoResponse(
        Long id,
        String nombre,
        Integer precio,
        Integer stock,
        Boolean oferta,
        Integer precioOferta,
        Boolean activo) {
}
