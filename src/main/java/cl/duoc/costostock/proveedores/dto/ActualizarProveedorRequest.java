package cl.duoc.costostock.proveedores.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** El RUT y la contrasena no se cambian por aqui. */
public record ActualizarProveedorRequest(
        @NotBlank(message = "La razon social es obligatoria") @Size(max = 120) String razonSocial,
        @NotBlank(message = "El giro es obligatorio") @Size(max = 80) String giro,
        @NotBlank(message = "La comuna es obligatoria") @Size(max = 60) String comuna,
        @NotBlank(message = "El telefono es obligatorio") String telefono) {
}
