package com.duoc.pasteleria.boleta.controller;

import com.duoc.pasteleria.boleta.config.RolesPermitidos;
import com.duoc.pasteleria.boleta.config.SesionUsuario;
import com.duoc.pasteleria.boleta.dto.BoletaResponse;
import com.duoc.pasteleria.boleta.dto.BoletaResumenResponse;
import com.duoc.pasteleria.boleta.dto.CompraRequest;
import com.duoc.pasteleria.boleta.dto.EstadoBoletaRequest;
import com.duoc.pasteleria.boleta.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Compra y consulta de boletas")
public class BoletaController {

    private final BoletaService service;

    @PostMapping
    @RolesPermitidos({"CLIENTE", "ADMIN"})
    @Operation(summary = "Comprar: crea la boleta con sus detalles (CLIENTE, ADMIN)",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BoletaResponse> comprar(@Valid @RequestBody CompraRequest request,
            @Parameter(hidden = true) @RequestAttribute(SesionUsuario.ATRIBUTO) SesionUsuario sesion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.comprar(request, sesion.uid()));
    }

    @GetMapping
    @RolesPermitidos({"ADMIN", "VENDEDOR"})
    @Operation(summary = "Listar todas las boletas (ADMIN, VENDEDOR)",
            security = @SecurityRequirement(name = "bearerAuth"))
    public List<BoletaResumenResponse> listar() {
        return service.listarTodas();
    }

    @GetMapping("/mias")
    @RolesPermitidos({"CLIENTE", "ADMIN"})
    @Operation(summary = "Listar las boletas del usuario del token (CLIENTE, ADMIN)",
            security = @SecurityRequirement(name = "bearerAuth"))
    public List<BoletaResumenResponse> mias(
            @Parameter(hidden = true) @RequestAttribute(SesionUsuario.ATRIBUTO) SesionUsuario sesion) {
        return service.listarDeUsuario(sesion.uid());
    }

    @GetMapping("/{id}")
    @RolesPermitidos({"ADMIN", "VENDEDOR", "CLIENTE"})
    @Operation(summary = "Obtener una boleta con sus detalles. CLIENTE solo la suya, si no 403",
            security = @SecurityRequirement(name = "bearerAuth"))
    public BoletaResponse obtener(@PathVariable Long id,
            @Parameter(hidden = true) @RequestAttribute(SesionUsuario.ATRIBUTO) SesionUsuario sesion) {
        return service.obtener(id, sesion.uid(), sesion.rol());
    }

    @PutMapping("/{id}")
    @RolesPermitidos("ADMIN")
    @Operation(summary = "Cambiar el estado de una boleta (ADMIN)",
            security = @SecurityRequirement(name = "bearerAuth"))
    public BoletaResumenResponse cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody EstadoBoletaRequest request) {
        return service.cambiarEstado(id, request.estado());
    }

    @DeleteMapping("/{id}")
    @RolesPermitidos("ADMIN")
    @Operation(summary = "Eliminar una boleta y sus detalles (ADMIN)",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
