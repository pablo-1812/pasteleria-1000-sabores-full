package com.duoc.pasteleria.detalleboleta.controller;

import com.duoc.pasteleria.detalleboleta.dto.DetalleBoletaResponse;
import com.duoc.pasteleria.detalleboleta.dto.DetalleLoteRequest;
import com.duoc.pasteleria.detalleboleta.service.DetalleBoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/internal/detalles-boleta")
@RequiredArgsConstructor
@Tag(name = "Interno (entre servicios)", description = "Requiere el header X-Internal-Key")
public class DetalleBoletaInternoController {

    private final DetalleBoletaService service;

    @PostMapping
    @Operation(summary = "Guardar todos los detalles de una compra en una sola transacción",
            security = @SecurityRequirement(name = "internalKey"))
    public ResponseEntity<List<DetalleBoletaResponse>> crearLote(@Valid @RequestBody DetalleLoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearLote(request));
    }

    @GetMapping("/boleta/{boletaId}")
    @Operation(summary = "Detalles de una boleta", security = @SecurityRequirement(name = "internalKey"))
    public List<DetalleBoletaResponse> porBoleta(@PathVariable Long boletaId) {
        return service.listarPorBoleta(boletaId);
    }

    @DeleteMapping("/boleta/{boletaId}")
    @Operation(summary = "Borrar los detalles de una boleta",
            security = @SecurityRequirement(name = "internalKey"))
    public ResponseEntity<Void> eliminarPorBoleta(@PathVariable Long boletaId) {
        service.eliminarPorBoleta(boletaId);
        return ResponseEntity.noContent().build();
    }
}
