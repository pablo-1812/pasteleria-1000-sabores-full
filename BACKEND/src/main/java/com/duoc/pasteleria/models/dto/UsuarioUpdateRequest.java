package com.duoc.pasteleria.models.dto;

import com.duoc.pasteleria.models.entities.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Edición por un ADMIN. Si "password" viene vacío o nulo, se conserva la contraseña actual. */
public record UsuarioUpdateRequest(
        @Pattern(regexp = "^\\d{7,8}-[\\dkK]$", message = "El RUT debe tener el formato 12345678-9") String rut,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @NotBlank(message = "El apellido es obligatorio") @Size(max = 100) String apellido,
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no es válido") @Size(max = 150) String email,
        @Pattern(regexp = "^$|^.{8,72}$", message = "La contraseña debe tener entre 8 y 72 caracteres") String password,
        @NotNull(message = "El rol es obligatorio") Rol rol,
        @NotNull(message = "El estado es obligatorio") Boolean activo) {
}
