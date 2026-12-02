package cl.duoc.costostock.proveedores.dto;

import cl.duoc.costostock.proveedores.model.Oferta;

/**
 * Oferta hacia la app. distanciaKm solo viene cuando el comprador
 * consulta con su ubicacion; en el resto es null.
 */
public record OfertaResponse(
        Long id, String proveedorRut, String titulo, String descripcion, String categoria,
        int precioOriginal, int precioOferta, int stockActual, long finVigencia,
        String comercio, String direccion, String comuna, double latitud, double longitud,
        double pesoKg, String imagenUrl, int descuento, Double distanciaKm) {

    public static OfertaResponse desde(Oferta o) {
        return desde(o, null);
    }

    public static OfertaResponse desde(Oferta o, Double distanciaKm) {
        int descuento = o.getPrecioOriginal() > 0
                ? ((o.getPrecioOriginal() - o.getPrecioOferta()) * 100) / o.getPrecioOriginal()
                : 0;
        return new OfertaResponse(o.getId(), o.getProveedorRut(), o.getTitulo(), o.getDescripcion(),
                o.getCategoria(), o.getPrecioOriginal(), o.getPrecioOferta(), o.getStockActual(),
                o.getFinVigencia(), o.getComercio(), o.getDireccion(), o.getComuna(),
                o.getLatitud(), o.getLongitud(), o.getPesoKg(), o.getImagenUrl(), descuento, distanciaKm);
    }
}
