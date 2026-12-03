package com.duoc.pasteleria.models.entities;

import java.util.Arrays;
import java.util.Optional;

/** Cupones de descuento válidos. El descuento lo aplica el servidor, nunca el frontend. */
public enum Cupon {
    FELICES50(50),
    DULCE10(10),
    MILSABORES(15);

    private final int porcentaje;

    Cupon(int porcentaje) {
        this.porcentaje = porcentaje;
    }

    public int getPorcentaje() {
        return porcentaje;
    }

    public int calcularDescuento(int subtotal) {
        return (int) Math.round(subtotal * porcentaje / 100.0);
    }

    /** Busca el cupón sin importar mayúsculas/espacios. Vacío si no existe. */
    public static Optional<Cupon> buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        String limpio = codigo.trim().toUpperCase();
        return Arrays.stream(values()).filter(c -> c.name().equals(limpio)).findFirst();
    }
}
