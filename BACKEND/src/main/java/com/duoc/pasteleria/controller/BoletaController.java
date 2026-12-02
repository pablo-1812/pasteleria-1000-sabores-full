package com.duoc.pasteleria.controller;

import com.duoc.pasteleria.models.dto.BoletaResponse;
import com.duoc.pasteleria.models.dto.BoletaResumenResponse;
import com.duoc.pasteleria.models.dto.CompraRequest;
import com.duoc.pasteleria.models.dto.EstadoBoletaRequest;
import com.duoc.pasteleria.security.AuthUser;
import com.duoc.pasteleria.services.BoletaService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Compra y consulta de boletas")
@SecurityRequirement(name = "bearerAuth")
public class BoletaController {

    private final BoletaService service;

    @PostMapping
    @Operation(summary = "Comprar: crea la boleta con sus detalles y descuenta stock (CLIENTE, ADMIN)")
    public ResponseEntity<BoletaResponse> comprar(@Valid @RequestBody CompraRequest request,
                                                  @AuthenticationPrincipal AuthUser actual) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.comprar(request, actual.id()));
    }

    @GetMapping
    @Operation(summary = "Listar todas las boletas (ADMIN, VENDEDOR)")
    public List<BoletaResumenResponse> listar() {
        return service.listarTodas();
    }

    @GetMapping("/mias")
    @Operation(summary = "Listar las boletas del usuario logueado (CLIENTE, ADMIN)")
    public List<BoletaResumenResponse> mias(@AuthenticationPrincipal AuthUser actual) {
        return service.listarDeUsuario(actual.id());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una boleta con sus detalles. CLIENTE solo la suya (si no, 403)")
    public BoletaResponse obtener(@PathVariable Long id, @AuthenticationPrincipal AuthUser actual) {
        return service.obtener(id, actual);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar el estado de una boleta: PAGADA o ANULADA (ADMIN)")
    public BoletaResumenResponse cambiarEstado(@PathVariable Long id,
                                               @Valid @RequestBody EstadoBoletaRequest request) {
        return service.cambiarEstado(id, request.estado());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una boleta y sus detalles (ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
