package com.duoc.pasteleria.controller;

import com.duoc.pasteleria.exception.NotFoundException;
import com.duoc.pasteleria.models.dto.CuponResponse;
import com.duoc.pasteleria.models.entities.Cupon;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cupones")
@Tag(name = "Cupones", description = "Validar códigos de descuento (público)")
public class CuponController {

    @GetMapping("/{codigo}")
    @Operation(summary = "Validar un cupón. Devuelve su porcentaje, o 404 si no existe")
    public CuponResponse validar(@PathVariable String codigo) {
        Cupon cupon = Cupon.buscar(codigo)
                .orElseThrow(() -> new NotFoundException("El cupón " + codigo + " no es válido"));
        return new CuponResponse(cupon.name(), cupon.getPorcentaje());
    }
}
