package com.duoc.pasteleria.boleta.dto;

import java.util.List;

public record DetalleLoteRequest(Long boletaId, List<DetalleItemRequest> items) {
}
