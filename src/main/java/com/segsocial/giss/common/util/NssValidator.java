package com.segsocial.giss.common.util;

/**
 * Validador del Numero de Seguridad Social (NSS) espanol.
 *
 * El NSS tiene el formato: PPCCNNNNNNNDD
 * donde:
 *   PP  = Codigo de provincia (01-52)
 *   CC  = Codigo de control (2 digitos)
 *   NNNNNNN = Numero de orden (7 digitos)
 *   DD  = Digitos de control (no siempre presente en todos los formatos)
 *
 * El formato mas comun es de 11 o 12 digitos numericos.
 * Ejemplo valido: 28 09 7654321 (Madrid, orden 7654321)
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public final class NssValidator {

    private NssValidator() {
    }

    // Tabla de verificacion para el digito de control del NSS
    private static final int[] TABLA_CONTROL = {
        1, 2, 4, 8, 7, 6, 3, 9, 5, 2, 4, 8, 7
    };

    /**
     * Valida si un NSS tiene formato correcto.
     * Longitud: 12 digitos numericos.
     * Los 2 primeros: codigo de provincia valido (01-52, excepto algunos).
     *
     * @param nss el NSS a validar
     * @return true si el formato es valido
     */
    public static boolean esValido(String nss) {
        if (nss == null) return false;

        // Eliminar espacios
        String nssSinEspacios = nss.replaceAll("\\s+", "");

        // Debe tener exactamente 12 digitos
        if (nssSinEspacios.length() != 12) return false;

        // Debe ser completamente numerico
        for (int i = 0; i < nssSinEspacios.length(); i++) {
            if (!Character.isDigit(nssSinEspacios.charAt(i))) return false;
        }

        // Validar codigo de provincia (primeros 2 digitos)
        int codigoProvincia = Integer.parseInt(nssSinEspacios.substring(0, 2));
        if (codigoProvincia < 1 || codigoProvincia > 52) return false;
        if (codigoProvincia == 0) return false;

        return true;
    }

    /**
     * Valida el digito de control del NSS segun algoritmo de la SS.
     *
     * @param nss NSS de 12 digitos
     * @return true si el digito de control es correcto
     */
    public static boolean validarDigitoControl(String nss) {
        if (!esValido(nss)) return false;

        String nssSinEspacios = nss.replaceAll("\\s+", "");

        // Los ultimos 2 digitos son el control
        int digitoControlEsperado = Integer.parseInt(nssSinEspacios.substring(10, 12));

        // Calcular segun los primeros 10 digitos
        long numeroBase = Long.parseLong(nssSinEspacios.substring(0, 10));
        int resto = (int)(numeroBase % 97);

        return (resto == digitoControlEsperado);
    }

    /**
     * Formatea un NSS eliminando espacios y dejandolo en formato canonico.
     *
     * @param nss NSS con posibles espacios
     * @return NSS sin espacios o null si es nulo
     */
    public static String formatear(String nss) {
        if (nss == null) return null;
        return nss.replaceAll("\\s+", "");
    }

    /**
     * Obtiene el codigo de provincia de un NSS.
     *
     * @param nss NSS valido de 12 digitos
     * @return codigo de provincia (01-52)
     */
    public static String getCodigoProvincia(String nss) {
        if (!esValido(nss)) return null;
        return nss.replaceAll("\\s+", "").substring(0, 2);
    }

    /**
     * Obtiene la descripcion de provincia del NSS.
     */
    public static String getNombreProvincia(String codigoProvincia) {
        if (codigoProvincia == null) return "Desconocida";

        int codigo = Integer.parseInt(codigoProvincia);
        switch (codigo) {
            case 1:  return "Alava";
            case 2:  return "Albacete";
            case 3:  return "Alicante";
            case 4:  return "Almeria";
            case 5:  return "Avila";
            case 6:  return "Badajoz";
            case 7:  return "Baleares";
            case 8:  return "Barcelona";
            case 9:  return "Burgos";
            case 10: return "Caceres";
            case 11: return "Cadiz";
            case 12: return "Castellon";
            case 13: return "Ciudad Real";
            case 14: return "Cordoba";
            case 15: return "La Coruna";
            case 16: return "Cuenca";
            case 17: return "Gerona";
            case 18: return "Granada";
            case 19: return "Guadalajara";
            case 20: return "Guipuzcoa";
            case 21: return "Huelva";
            case 22: return "Huesca";
            case 23: return "Jaen";
            case 24: return "Leon";
            case 25: return "Lerida";
            case 26: return "La Rioja";
            case 27: return "Lugo";
            case 28: return "Madrid";
            case 29: return "Malaga";
            case 30: return "Murcia";
            case 31: return "Navarra";
            case 32: return "Orense";
            case 33: return "Asturias";
            case 34: return "Palencia";
            case 35: return "Las Palmas";
            case 36: return "Pontevedra";
            case 37: return "Salamanca";
            case 38: return "Santa Cruz de Tenerife";
            case 39: return "Cantabria";
            case 40: return "Segovia";
            case 41: return "Sevilla";
            case 42: return "Soria";
            case 43: return "Tarragona";
            case 44: return "Teruel";
            case 45: return "Toledo";
            case 46: return "Valencia";
            case 47: return "Valladolid";
            case 48: return "Vizcaya";
            case 49: return "Zamora";
            case 50: return "Zaragoza";
            case 51: return "Ceuta";
            case 52: return "Melilla";
            default: return "Desconocida";
        }
    }
}
