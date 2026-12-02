package cl.duoc.costostock.proveedores.controller;

import cl.duoc.costostock.proveedores.dto.OfertaRequest;
import cl.duoc.costostock.proveedores.dto.OfertaResponse;
import cl.duoc.costostock.proveedores.security.TokenService;
import cl.duoc.costostock.proveedores.service.OfertaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Gestion de ofertas del proveedor autenticado: todo exige su token. */
@RestController
@RequestMapping("/api/proveedores/{rut}/ofertas")
public class OfertaProveedorController {

    private final OfertaService servicio;
    private final TokenService tokens;

    public OfertaProveedorController(OfertaService servicio, TokenService tokens) {
        this.servicio = servicio;
        this.tokens = tokens;
    }

    @GetMapping
    public List<OfertaResponse> listar(@PathVariable String rut,
                                       @RequestHeader(value = "Authorization", required = false) String auth) {
        tokens.exigirPropietario(auth, rut);
        return servicio.listarDelProveedor(rut);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfertaResponse crear(@PathVariable String rut,
                                @RequestHeader(value = "Authorization", required = false) String auth,
                                @Valid @RequestBody OfertaRequest req) {
        tokens.exigirPropietario(auth, rut);
        return servicio.crear(rut, req);
    }

    @PutMapping("/{id}")
    public OfertaResponse actualizar(@PathVariable String rut, @PathVariable long id,
                                     @RequestHeader(value = "Authorization", required = false) String auth,
                                     @Valid @RequestBody OfertaRequest req) {
        tokens.exigirPropietario(auth, rut);
        return servicio.actualizar(rut, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String rut, @PathVariable long id,
                         @RequestHeader(value = "Authorization", required = false) String auth) {
        tokens.exigirPropietario(auth, rut);
        servicio.eliminar(rut, id);
    }
}
