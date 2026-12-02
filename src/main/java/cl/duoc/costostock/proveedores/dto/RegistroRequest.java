package cl.duoc.costostock.proveedores.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @NotBlank(message = "El RUT es obligatorio") String rut,
        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 6, max = 72, message = "La contrasena debe tener entre 6 y 72 caracteres") String password,
        @NotBlank(message = "La razon social es obligatoria") @Size(max = 120) String razonSocial,
        @NotBlank(message = "El giro es obligatorio") @Size(max = 80) String giro,
        @NotBlank(message = "La comuna es obligatoria") @Size(max = 60) String comuna,
        @NotBlank(message = "El telefono es obligatorio") String telefono) {
}
