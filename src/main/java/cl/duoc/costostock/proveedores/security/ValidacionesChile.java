package cl.duoc.costostock.proveedores.security;

import java.util.regex.Pattern;

/** Mismas reglas de RUT y telefono que usa la app (utilsproveedor). */
public final class ValidacionesChile {

    private static final Pattern REGEX_RUT = Pattern.compile("^\\d{7,8}[\\dK]$");
    private static final Pattern REGEX_TELEFONO = Pattern.compile("^9\\d{8}$");

    private ValidacionesChile() { }

    /** Quita puntos, guion y espacios, y deja la K en mayuscula. */
    public static String normalizarRut(String rut) {
        if (rut == null) return "";
        return rut.replaceAll("[.\\-\\s]", "").toUpperCase();
    }

    /** Valida formato y digito verificador (modulo 11). */
    public static boolean rutValido(String rut) {
        String limpio = normalizarRut(rut);
        if (!REGEX_RUT.matcher(limpio).matches()) return false;

        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);

        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.digit(cuerpo.charAt(i), 10) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }

        int res = 11 - (suma % 11);
        char esperado = switch (res) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> Character.forDigit(res, 10);
        };
        return dv == esperado;
    }

    /** Devuelve "+569XXXXXXXX" o null si no es un celular chileno valido. */
    public static String normalizarTelefono(String telefono) {
        if (telefono == null) return null;
        String limpio = telefono.trim().replaceAll("[\\s\\-]", "");
        if (limpio.startsWith("+56")) limpio = limpio.substring(3);
        return REGEX_TELEFONO.matcher(limpio).matches() ? "+56" + limpio : null;
    }
}
