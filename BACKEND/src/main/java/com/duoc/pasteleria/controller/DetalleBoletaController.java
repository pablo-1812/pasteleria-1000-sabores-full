package com.duoc.pasteleria.controller;

import com.duoc.pasteleria.models.dto.DetalleBoletaRequest;
import com.duoc.pasteleria.models.dto.DetalleBoletaResponse;
import com.duoc.pasteleria.services.DetalleBoletaService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/detalles-boleta")
@RequiredArgsConstructor
@Tag(name = "Detalles de boleta", description = "CRUD de las líneas de una boleta")
@SecurityRequirement(name = "bearerAuth")
public class DetalleBoletaController {

    private final DetalleBoletaService service;

    @GetMapping
    @Operation(summary = "Listar detalles (ADMIN, VENDEDOR)")
    public List<DetalleBoletaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un detalle por id (ADMIN, VENDEDOR)")
    public DetalleBoletaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Agregar un detalle a una boleta (ADMIN). Recalcula el total")
    public ResponseEntity<DetalleBoletaResponse> crear(@Valid @RequestBody DetalleBoletaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar detalle (ADMIN). Recalcula el total")
    public DetalleBoletaResponse actualizar(@PathVariable Long id, @Valid @RequestBody DetalleBoletaRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar detalle (ADMIN). Recalcula el total")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
