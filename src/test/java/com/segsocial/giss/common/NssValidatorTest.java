package com.segsocial.giss.common;

import com.segsocial.giss.common.util.NssValidator;
import junit.framework.TestCase;

/**
 * Tests unitarios para la validación del Número de Seguridad Social (NSS).
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class NssValidatorTest extends TestCase {

    public void testNssValidoFormato12Digitos() {
        // NSS válido: 12 dígitos, provincia 28 (Madrid)
        assertTrue("NSS de 12 digitos con provincia valida debe ser valido",
                NssValidator.esValido("281234567890"));
    }

    public void testNssInvalidoMenosDe12Digitos() {
        assertFalse("NSS de menos de 12 digitos debe ser invalido",
                NssValidator.esValido("28123456789"));
    }

    public void testNssInvalidoMasDe12Digitos() {
        assertFalse("NSS de mas de 12 digitos debe ser invalido",
                NssValidator.esValido("2812345678901"));
    }

    public void testNssInvalidoConLetras() {
        assertFalse("NSS con letras debe ser invalido",
                NssValidator.esValido("2812345A7890"));
    }

    public void testNssInvalidoNulo() {
        assertFalse("NSS nulo debe ser invalido",
                NssValidator.esValido(null));
    }

    public void testNssInvalidoVacio() {
        assertFalse("NSS vacio debe ser invalido",
                NssValidator.esValido(""));
    }

    public void testNssInvalidoProvinciaCoeroCero() {
        // Provincia 00 no existe
        assertFalse("NSS con provincia 00 debe ser invalido",
                NssValidator.esValido("001234567890"));
    }

    public void testNssInvalidoProvinciaMayorQue52() {
        // Provincia 53 no existe en España
        assertFalse("NSS con provincia 53 debe ser invalido",
                NssValidator.esValido("531234567890"));
    }

    public void testNssValidoTodasLasProvincias() {
        // Probar las provincias límite (01 Álava, 52 Melilla)
        assertTrue("Provincia 01 debe ser valida", NssValidator.esValido("011234567890"));
        assertTrue("Provincia 52 debe ser valida", NssValidator.esValido("521234567890"));
    }

    public void testNssValidoProvinciaBarcelona() {
        assertTrue("NSS con provincia Barcelona (08) debe ser valido",
                NssValidator.esValido("081234567890"));
    }

    public void testObtenerNombreProvinciaConocida() {
        String nombre = NssValidator.getNombreProvincia("28");
        assertNotNull("Nombre de provincia no debe ser null", nombre);
        assertTrue("Nombre de Madrid debe contener 'Madrid'",
                nombre.indexOf("Madrid") >= 0);
    }

    public void testObtenerNombreProvinciaDesconocida() {
        String nombre = NssValidator.getNombreProvincia("99");
        assertNotNull("getNombreProvincia no debe retornar null", nombre);
    }

    public void testNssInvalidoEspacios() {
        // NSS con espacios no debe ser válido
        assertFalse("NSS con espacios debe ser invalido",
                NssValidator.esValido("28 1234567890"));
    }
}
