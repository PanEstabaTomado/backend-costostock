package cl.duoc.costostock.proveedores.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo para crear o editar una oferta. Se usan tipos envoltorio
 * (Integer, Double) para que un campo ausente se detecte como error en
 * vez de quedar en 0 en silencio.
 */
public record OfertaRequest(
        @NotBlank(message = "El titulo es obligatorio") @Size(max = 120) String titulo,
        @NotBlank(message = "La descripcion es obligatoria") @Size(max = 500) String descripcion,
        @NotBlank(message = "La categoria es obligatoria") @Size(max = 60) String categoria,
        @NotNull @Min(value = 1, message = "El precio original debe ser mayor a 0") Integer precioOriginal,
        @NotNull @Min(value = 1, message = "El precio de oferta debe ser mayor a 0") Integer precioOferta,
        @NotNull @Min(value = 0, message = "El stock no puede ser negativo") Integer stockActual,
        @NotNull(message = "El fin de vigencia es obligatorio") Long finVigencia,
        @NotBlank(message = "El comercio es obligatorio") @Size(max = 120) String comercio,
        @NotBlank(message = "La direccion es obligatoria") @Size(max = 200) String direccion,
        @NotBlank(message = "La comuna es obligatoria") @Size(max = 60) String comuna,
        @NotNull @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0") Double latitud,
        @NotNull @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0") Double longitud,
        @NotNull @Positive(message = "El peso debe ser mayor a 0") Double pesoKg,
        @Size(max = 500) String imagenUrl) {
}
