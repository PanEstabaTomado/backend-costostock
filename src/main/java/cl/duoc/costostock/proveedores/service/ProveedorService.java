package cl.duoc.costostock.proveedores.service;

import cl.duoc.costostock.proveedores.dto.ActualizarProveedorRequest;
import cl.duoc.costostock.proveedores.dto.LoginRequest;
import cl.duoc.costostock.proveedores.dto.LoginResponse;
import cl.duoc.costostock.proveedores.dto.ProveedorResponse;
import cl.duoc.costostock.proveedores.dto.RegistroRequest;
import cl.duoc.costostock.proveedores.exception.ApiException;
import cl.duoc.costostock.proveedores.model.Proveedor;
import cl.duoc.costostock.proveedores.repository.ProveedorRepository;
import cl.duoc.costostock.proveedores.security.TokenService;
import cl.duoc.costostock.proveedores.security.ValidacionesChile;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ProveedorService {

    private static final String CREDENCIALES_INVALIDAS = "Usuario o contrasena incorrectos.";

    private final ProveedorRepository repo;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public ProveedorService(ProveedorRepository repo, PasswordEncoder encoder, TokenService tokens) {
        this.repo = repo;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    public ProveedorResponse registrar(RegistroRequest req) {
        if (!ValidacionesChile.rutValido(req.rut())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El formato de RUT no es valido.");
        }
        String telefono = telefonoOError(req.telefono());
        String rut = ValidacionesChile.normalizarRut(req.rut());

        if (repo.existsById(rut)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un proveedor registrado con ese RUT.");
        }
        Proveedor nuevo = new Proveedor(rut, encoder.encode(req.password()),
                req.razonSocial().trim(), req.giro().trim(), req.comuna().trim(), telefono);
        return ProveedorResponse.desde(repo.save(nuevo));
    }

    public LoginResponse login(LoginRequest req) {
        String rut = ValidacionesChile.normalizarRut(req.rut());
        // Mismo mensaje si el RUT no existe o la clave esta mal: no revela cuales RUT estan registrados.
        Proveedor p = repo.findById(rut)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, CREDENCIALES_INVALIDAS));
        if (!encoder.matches(req.password(), p.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, CREDENCIALES_INVALIDAS);
        }
        return new LoginResponse(tokens.emitir(p.getRut()), ProveedorResponse.desde(p));
    }

    public ProveedorResponse obtener(String rutCrudo) {
        return ProveedorResponse.desde(buscar(rutCrudo));
    }

    public ProveedorResponse actualizar(String rutCrudo, ActualizarProveedorRequest req) {
        Proveedor p = buscar(rutCrudo);
        p.setRazonSocial(req.razonSocial().trim());
        p.setGiro(req.giro().trim());
        p.setComuna(req.comuna().trim());
        p.setTelefono(telefonoOError(req.telefono()));
        return ProveedorResponse.desde(repo.save(p));
    }

    private Proveedor buscar(String rutCrudo) {
        return repo.findById(ValidacionesChile.normalizarRut(rutCrudo))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Proveedor no encontrado."));
    }

    private static String telefonoOError(String crudo) {
        String telefono = ValidacionesChile.normalizarTelefono(crudo);
        if (telefono == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El telefono debe ser un celular chileno (9 XXXX XXXX).");
        }
        return telefono;
    }
}
