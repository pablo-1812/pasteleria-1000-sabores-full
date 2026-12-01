package com.duoc.pasteleria.boleta.dto;

public record DetalleItemRequest(Long productoId, Integer cantidad, Integer precioUnitario) {
}
