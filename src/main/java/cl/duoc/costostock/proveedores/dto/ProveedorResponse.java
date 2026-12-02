package cl.duoc.costostock.proveedores.dto;

import cl.duoc.costostock.proveedores.model.Proveedor;

/** Lo que sale hacia la app. Nunca incluye el hash de la contrasena. */
public record ProveedorResponse(String rut, String razonSocial, String giro, String comuna, String telefono) {

    public static ProveedorResponse desde(Proveedor p) {
        return new ProveedorResponse(p.getRut(), p.getRazonSocial(), p.getGiro(), p.getComuna(), p.getTelefono());
    }
}
