package com.duoc.pasteleria.producto.controller;

import com.duoc.pasteleria.producto.dto.ProductoResponse;
import com.duoc.pasteleria.producto.dto.StockRequest;
import com.duoc.pasteleria.producto.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/internal/productos")
@RequiredArgsConstructor
@Tag(name = "Interno (entre servicios)", description = "Requiere el header X-Internal-Key")
public class ProductoInternoController {

    private final ProductoService service;

    @PatchMapping("/{id}/stock/descontar")
    @Operation(summary = "Descontar stock (409 si es insuficiente)",
            security = @SecurityRequirement(name = "internalKey"))
    public ProductoResponse descontar(@PathVariable Long id, @Valid @RequestBody StockRequest request) {
        return service.descontarStock(id, request.cantidad());
    }

    @PatchMapping("/{id}/stock/reponer")
    @Operation(summary = "Reponer stock (compensación de una compra fallida)",
            security = @SecurityRequirement(name = "internalKey"))
    public ProductoResponse reponer(@PathVariable Long id, @Valid @RequestBody StockRequest request) {
        return service.reponerStock(id, request.cantidad());
    }
}
