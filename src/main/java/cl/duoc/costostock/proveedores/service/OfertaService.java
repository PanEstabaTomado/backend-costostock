package cl.duoc.costostock.proveedores.service;

import cl.duoc.costostock.proveedores.dto.OfertaRequest;
import cl.duoc.costostock.proveedores.dto.OfertaResponse;
import cl.duoc.costostock.proveedores.exception.ApiException;
import cl.duoc.costostock.proveedores.model.Oferta;
import cl.duoc.costostock.proveedores.repository.OfertaRepository;
import cl.duoc.costostock.proveedores.repository.ProveedorRepository;
import cl.duoc.costostock.proveedores.security.ValidacionesChile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class OfertaService {

    private static final double RADIO_TIERRA_KM = 6371.0;

    private final OfertaRepository ofertas;
    private final ProveedorRepository proveedores;

    public OfertaService(OfertaRepository ofertas, ProveedorRepository proveedores) {
        this.ofertas = ofertas;
        this.proveedores = proveedores;
    }

    // ---------------- Gestion del proveedor ----------------

    public List<OfertaResponse> listarDelProveedor(String rutCrudo) {
        String rut = ValidacionesChile.normalizarRut(rutCrudo);
        return ofertas.findByProveedorRutOrderByIdDesc(rut).stream().map(OfertaResponse::desde).toList();
    }

    public OfertaResponse crear(String rutCrudo, OfertaRequest req) {
        String rut = ValidacionesChile.normalizarRut(rutCrudo);
        if (!proveedores.existsById(rut)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Proveedor no encontrado.");
        }
        validarReglas(rut, req, 0L, true);
        Oferta o = new Oferta();
        o.setProveedorRut(rut);
        copiar(req, o);
        return OfertaResponse.desde(ofertas.save(o));
    }

    public OfertaResponse actualizar(String rutCrudo, long id, OfertaRequest req) {
        String rut = ValidacionesChile.normalizarRut(rutCrudo);
        Oferta o = propia(rut, id);
        // Al editar se permite una fecha ya vencida (por ejemplo para marcar stock 0),
        // pero no se admiten precios incoherentes ni duplicados.
        validarReglas(rut, req, id, false);
        copiar(req, o);
        return OfertaResponse.desde(ofertas.save(o));
    }

    public void eliminar(String rutCrudo, long id) {
        String rut = ValidacionesChile.normalizarRut(rutCrudo);
        ofertas.delete(propia(rut, id));
    }

    // ---------------- Consulta del comprador ----------------

    /**
     * Ofertas vigentes con filtros opcionales. Si llegan lat, lng y
     * radioKm, se filtra por cercania y se ordena de la mas cercana a
     * la mas lejana (distancia de Haversine).
     */
    public List<OfertaResponse> listarPublicas(String categoria, String comuna,
                                               Double lat, Double lng, Double radioKm) {
        long ahora = System.currentTimeMillis();
        boolean conUbicacion = lat != null && lng != null;

        Comparator<OfertaResponse> orden = conUbicacion
                ? Comparator.comparing(OfertaResponse::distanciaKm)
                : Comparator.comparing(OfertaResponse::id, Comparator.reverseOrder());

        return ofertas.findByFinVigenciaGreaterThanAndStockActualGreaterThan(ahora, 0).stream()
                .filter(o -> categoria == null || categoria.isBlank() || o.getCategoria().equalsIgnoreCase(categoria))
                .filter(o -> comuna == null || comuna.isBlank() || o.getComuna().equalsIgnoreCase(comuna))
                .map(o -> OfertaResponse.desde(o, conUbicacion
                        ? distanciaKm(lat, lng, o.getLatitud(), o.getLongitud()) : null))
                .filter(r -> !conUbicacion || radioKm == null || r.distanciaKm() <= radioKm)
                .sorted(orden)
                .toList();
    }

    // ---------------- Internos ----------------

    static double distanciaKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return RADIO_TIERRA_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private Oferta propia(String rut, long id) {
        // Se busca por id Y por proveedor: una oferta ajena responde 404, no 403,
        // para no revelar que existe.
        return ofertas.findByIdAndProveedorRut(id, rut)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Oferta no encontrada."));
    }

    private void validarReglas(String rut, OfertaRequest req, long excluirId, boolean exigirFuturo) {
        long ahora = System.currentTimeMillis();
        if (req.precioOferta() >= req.precioOriginal()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El precio de oferta debe ser menor al precio original.");
        }
        if (exigirFuturo && req.finVigencia() <= ahora) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El fin de vigencia debe ser una fecha futura.");
        }
        if (ofertas.existsByProveedorRutAndTituloIgnoreCaseAndComercioIgnoreCaseAndFinVigenciaGreaterThanAndIdNot(
                rut, req.titulo().trim(), req.comercio().trim(), ahora, excluirId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya tienes una oferta vigente con ese producto en ese comercio.");
        }
    }

    private static void copiar(OfertaRequest r, Oferta o) {
        o.setTitulo(r.titulo().trim());
        o.setDescripcion(r.descripcion().trim());
        o.setCategoria(r.categoria().trim());
        o.setPrecioOriginal(r.precioOriginal());
        o.setPrecioOferta(r.precioOferta());
        o.setStockActual(r.stockActual());
        o.setFinVigencia(r.finVigencia());
        o.setComercio(r.comercio().trim());
        o.setDireccion(r.direccion().trim());
        o.setComuna(r.comuna().trim());
        o.setLatitud(r.latitud());
        o.setLongitud(r.longitud());
        o.setPesoKg(r.pesoKg());
        o.setImagenUrl(r.imagenUrl() == null ? "" : r.imagenUrl().trim());
    }
}
