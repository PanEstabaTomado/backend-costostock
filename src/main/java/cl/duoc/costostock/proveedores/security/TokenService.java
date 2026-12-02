package cl.duoc.costostock.proveedores.security;

import cl.duoc.costostock.proveedores.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Token de sesion firmado, sin estado en el servidor.
 *
 * Formato: base64url("RUT|expiracionMs") + "." + base64url(HMAC-SHA256).
 * Nadie puede fabricar o alterar uno sin conocer la clave del servidor,
 * y vence solo, asi que no hace falta guardar sesiones en la base.
 */
@Service
public class TokenService {

    private static final String ALGORITMO = "HmacSHA256";
    private static final String PREFIJO = "Bearer ";

    private final byte[] clave;
    private final long validezMs;

    public TokenService(@Value("${app.token.secret}") String secreto,
                        @Value("${app.token.horas-validez:24}") long horasValidez) {
        if (secreto == null || secreto.length() < 32) {
            throw new IllegalStateException("app.token.secret debe tener al menos 32 caracteres");
        }
        this.clave = secreto.getBytes(StandardCharsets.UTF_8);
        this.validezMs = horasValidez * 3_600_000L;
    }

    public String emitir(String rut) {
        return emitir(rut, System.currentTimeMillis());
    }

    String emitir(String rut, long ahoraMs) {
        String carga = rut + "|" + (ahoraMs + validezMs);
        byte[] bytes = carga.getBytes(StandardCharsets.UTF_8);
        return b64(bytes) + "." + b64(firmar(bytes));
    }

    /** Devuelve el RUT del token, o lanza 401 si es invalido o vencio. */
    public String rutDe(String token) {
        return rutDe(token, System.currentTimeMillis());
    }

    String rutDe(String token, long ahoraMs) {
        try {
            String[] partes = token.split("\\.");
            if (partes.length != 2) throw sesionInvalida();

            byte[] carga = Base64.getUrlDecoder().decode(partes[0]);
            byte[] firma = Base64.getUrlDecoder().decode(partes[1]);
            if (!MessageDigest.isEqual(firma, firmar(carga))) throw sesionInvalida();

            String[] campos = new String(carga, StandardCharsets.UTF_8).split("\\|");
            if (campos.length != 2 || Long.parseLong(campos[1]) < ahoraMs) throw sesionInvalida();
            return campos[0];
        } catch (IllegalArgumentException e) {
            // Base64 o numero mal formado
            throw sesionInvalida();
        }
    }

    /**
     * Exige que la peticion venga con "Authorization: Bearer ..." y que
     * el token pertenezca al proveedor de la URL.
     * 401 = no hay sesion valida; 403 = hay sesion pero es de otro proveedor.
     */
    public void exigirPropietario(String cabeceraAuthorization, String rutDeLaUrl) {
        if (cabeceraAuthorization == null || !cabeceraAuthorization.startsWith(PREFIJO)) {
            throw sesionInvalida();
        }
        String rutToken = rutDe(cabeceraAuthorization.substring(PREFIJO.length()).trim());
        if (!rutToken.equals(ValidacionesChile.normalizarRut(rutDeLaUrl))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso sobre este proveedor.");
        }
    }

    private byte[] firmar(byte[] datos) {
        try {
            Mac mac = Mac.getInstance(ALGORITMO);
            mac.init(new SecretKeySpec(clave, ALGORITMO));
            return mac.doFinal(datos);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String b64(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static ApiException sesionInvalida() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "Sesion invalida o vencida. Inicia sesion de nuevo.");
    }
}
