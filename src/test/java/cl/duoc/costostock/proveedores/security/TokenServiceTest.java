package cl.duoc.costostock.proveedores.security;

import cl.duoc.costostock.proveedores.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private static final String SECRETO = "clave-de-prueba-de-al-menos-32-caracteres-1234";
    private final TokenService servicio = new TokenService(SECRETO, 1);

    @Test
    void tokenEmitidoDevuelveElMismoRut() {
        String token = servicio.emitir("123456785", 1_000L);
        assertEquals("123456785", servicio.rutDe(token, 2_000L));
    }

    @Test
    void tokenVencidoSeRechazaConUnauthorized() {
        String token = servicio.emitir("123456785", 0L);
        long dosHorasDespues = 2 * 3_600_000L;
        ApiException e = assertThrows(ApiException.class, () -> servicio.rutDe(token, dosHorasDespues));
        assertEquals(HttpStatus.UNAUTHORIZED, e.getEstado());
    }

    @Test
    void tokenAlteradoSeRechaza() {
        String token = servicio.emitir("123456785", 1_000L);
        String[] partes = token.split("\\.");
        // Se cambia la carga por la de otro RUT conservando la firma original
        String otraCarga = java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("999999999|99999999999".getBytes());
        String falso = otraCarga + "." + partes[1];
        assertThrows(ApiException.class, () -> servicio.rutDe(falso, 2_000L));
    }

    @Test
    void tokenFirmadoConOtraClaveSeRechaza() {
        TokenService ajeno = new TokenService("otra-clave-distinta-de-mas-de-32-caracteres!!", 1);
        String token = ajeno.emitir("123456785", 1_000L);
        assertThrows(ApiException.class, () -> servicio.rutDe(token, 2_000L));
    }

    @Test
    void basuraComoTokenSeRechazaSinFallarConError500() {
        assertThrows(ApiException.class, () -> servicio.rutDe("esto-no-es-un-token", 1L));
        assertThrows(ApiException.class, () -> servicio.rutDe("a.b", 1L));
    }

    @Test
    void sinCabeceraAuthorizationDa401() {
        ApiException e = assertThrows(ApiException.class,
                () -> servicio.exigirPropietario(null, "12.345.678-5"));
        assertEquals(HttpStatus.UNAUTHORIZED, e.getEstado());
    }

    @Test
    void tokenDeOtroProveedorDa403() {
        String token = servicio.emitir("111111111");
        ApiException e = assertThrows(ApiException.class,
                () -> servicio.exigirPropietario("Bearer " + token, "12.345.678-5"));
        assertEquals(HttpStatus.FORBIDDEN, e.getEstado());
    }

    @Test
    void tokenDelPropioProveedorPasaAunqueElRutVengaConFormato() {
        String token = servicio.emitir("123456785");
        assertDoesNotThrow(() -> servicio.exigirPropietario("Bearer " + token, "12.345.678-5"));
    }

    @Test
    void secretoCortoNoDejaArrancar() {
        assertThrows(IllegalStateException.class, () -> new TokenService("corta", 1));
    }
}
