package cl.duoc.costostock.proveedores.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidacionesChileTest {

    @Test
    void rutValidoConFormatoYSinFormato() {
        assertTrue(ValidacionesChile.rutValido("12.345.678-5"));
        assertTrue(ValidacionesChile.rutValido("123456785"));
    }

    @Test
    void rutConDigitoVerificadorIncorrectoSeRechaza() {
        assertFalse(ValidacionesChile.rutValido("12.345.678-9"));
    }

    @Test
    void rutConKMinusculaSeAcepta() {
        assertTrue(ValidacionesChile.rutValido("10.000.013-k"));
    }

    @Test
    void rutVacioONuloSeRechaza() {
        assertFalse(ValidacionesChile.rutValido(""));
        assertFalse(ValidacionesChile.rutValido(null));
    }

    @Test
    void normalizarRutQuitaPuntosGuionYPoneKEnMayuscula() {
        assertEquals("10000013K", ValidacionesChile.normalizarRut(" 10.000.013-k "));
    }

    @Test
    void telefonoSeNormalizaConPrefijoChile() {
        assertEquals("+56912345678", ValidacionesChile.normalizarTelefono("9 1234 5678"));
        assertEquals("+56912345678", ValidacionesChile.normalizarTelefono("+56 9 1234-5678"));
    }

    @Test
    void telefonoQueNoEsCelularSeRechaza() {
        assertNull(ValidacionesChile.normalizarTelefono("221234567"));
        assertNull(ValidacionesChile.normalizarTelefono("abc"));
        assertNull(ValidacionesChile.normalizarTelefono(null));
    }
}
