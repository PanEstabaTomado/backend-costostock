package cl.duoc.costostock.proveedores.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El RUT es obligatorio") String rut,
        @NotBlank(message = "La contrasena es obligatoria") String password) {
}
