package com.duoc.pasteleria.detalleboleta.controller;

import com.duoc.pasteleria.detalleboleta.config.RolesPermitidos;
import com.duoc.pasteleria.detalleboleta.dto.DetalleBoletaRequest;
import com.duoc.pasteleria.detalleboleta.dto.DetalleBoletaResponse;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/detalles-boleta")
@RequiredArgsConstructor
@Tag(name = "Detalles de boleta", description = "CRUD de los detalles de una boleta")
public class DetalleBoletaController {

    private final DetalleBoletaService service;

    @GetMapping
    @RolesPermitidos({"ADMIN", "VENDEDOR"})
    @Operation(summary = "Listar detalles (ADMIN, VENDEDOR)", security = @SecurityRequirement(name = "bearerAuth"))
    public List<DetalleBoletaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @RolesPermitidos({"ADMIN", "VENDEDOR"})
    @Operation(summary = "Obtener un detalle por id (ADMIN, VENDEDOR)",
            security = @SecurityRequirement(name = "bearerAuth"))
    public DetalleBoletaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @RolesPermitidos("ADMIN")
    @Operation(summary = "Crear detalle (ADMIN). El subtotal se calcula en el servidor",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<DetalleBoletaResponse> crear(@Valid @RequestBody DetalleBoletaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    @RolesPermitidos("ADMIN")
    @Operation(summary = "Actualizar detalle (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    public DetalleBoletaResponse actualizar(@PathVariable Long id, @Valid @RequestBody DetalleBoletaRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @RolesPermitidos("ADMIN")
    @Operation(summary = "Eliminar detalle (ADMIN)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
