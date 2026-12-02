package cl.duoc.costostock.proveedores.controller;

import cl.duoc.costostock.proveedores.dto.ActualizarProveedorRequest;
import cl.duoc.costostock.proveedores.dto.LoginRequest;
import cl.duoc.costostock.proveedores.dto.LoginResponse;
import cl.duoc.costostock.proveedores.dto.ProveedorResponse;
import cl.duoc.costostock.proveedores.dto.RegistroRequest;
import cl.duoc.costostock.proveedores.security.TokenService;
import cl.duoc.costostock.proveedores.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {

    private final ProveedorService servicio;
    private final TokenService tokens;

    public ProveedorController(ProveedorService servicio, TokenService tokens) {
        this.servicio = servicio;
        this.tokens = tokens;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public ProveedorResponse registrar(@Valid @RequestBody RegistroRequest req) {
        return servicio.registrar(req);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return servicio.login(req);
    }

    @GetMapping("/{rut}")
    public ProveedorResponse obtener(@PathVariable String rut,
                                     @RequestHeader(value = "Authorization", required = false) String auth) {
        tokens.exigirPropietario(auth, rut);
        return servicio.obtener(rut);
    }

    @PutMapping("/{rut}")
    public ProveedorResponse actualizar(@PathVariable String rut,
                                        @RequestHeader(value = "Authorization", required = false) String auth,
                                        @Valid @RequestBody ActualizarProveedorRequest req) {
        tokens.exigirPropietario(auth, rut);
        return servicio.actualizar(rut, req);
    }
}
