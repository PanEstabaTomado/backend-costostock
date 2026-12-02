package cl.duoc.costostock.proveedores.controller;

import cl.duoc.costostock.proveedores.dto.OfertaResponse;
import cl.duoc.costostock.proveedores.service.OfertaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Catalogo que consulta el comprador. Publico: no requiere sesion. */
@RestController
@RequestMapping("/api/ofertas")
public class OfertaPublicaController {

    private final OfertaService servicio;

    public OfertaPublicaController(OfertaService servicio) {
        this.servicio = servicio;
    }

    /** Ej: GET /api/ofertas?lat=-33.04&lng=-71.62&radioKm=5&categoria=Lacteos */
    @GetMapping
    public List<OfertaResponse> listar(@RequestParam(required = false) String categoria,
                                       @RequestParam(required = false) String comuna,
                                       @RequestParam(required = false) Double lat,
                                       @RequestParam(required = false) Double lng,
                                       @RequestParam(required = false) Double radioKm) {
        return servicio.listarPublicas(categoria, comuna, lat, lng, radioKm);
    }
}
