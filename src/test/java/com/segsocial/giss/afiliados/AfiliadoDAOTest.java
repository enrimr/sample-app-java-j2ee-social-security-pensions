package com.segsocial.giss.afiliados;

import com.segsocial.giss.afiliados.dao.AfiliadoDAO;
import com.segsocial.giss.afiliados.model.Afiliado;
import com.segsocial.giss.common.util.NssValidator;
import junit.framework.TestCase;
import java.util.Date;

/**
 * Tests unitarios para AfiliadoDAO.
 *
 * NOTA: Estos tests son de unidad básicos.
 * Los tests de integración que requieren base de datos
 * deben ejecutarse con un entorno JBoss/Oracle configurado.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class AfiliadoDAOTest extends TestCase {

    /**
     * Test: creación correcta de un objeto Afiliado
     */
    public void testCrearAfiliado() {
        Afiliado afiliado = new Afiliado();
        afiliado.setNss("281234567890");
        afiliado.setNif("12345678A");
        afiliado.setNombre("Juan");
        afiliado.setApellido1("García");
        afiliado.setFechaNacimiento(new Date());
        afiliado.setSexo("H");
        afiliado.setEstado("ALTA");
        afiliado.setRegimen("GENERAL");

        assertNotNull("El afiliado no debe ser nulo", afiliado);
        assertEquals("NSS incorrecto", "281234567890", afiliado.getNss());
        assertEquals("NIF incorrecto", "12345678A", afiliado.getNif());
        assertEquals("Estado incorrecto", "ALTA", afiliado.getEstado());
    }

    /**
     * Test: getNombreCompleto devuelve nombre y apellidos concatenados
     */
    public void testNombreCompleto() {
        Afiliado afiliado = new Afiliado();
        afiliado.setNombre("Juan");
        afiliado.setApellido1("García");
        afiliado.setApellido2("Fernández");

        String nombreCompleto = afiliado.getNombreCompleto();
        assertNotNull("Nombre completo no debe ser null", nombreCompleto);
        assertTrue("Debe contener el nombre",
                nombreCompleto.indexOf("Juan") >= 0);
        assertTrue("Debe contener el primer apellido",
                nombreCompleto.indexOf("García") >= 0);
    }

    /**
     * Test: isEnAlta devuelve true cuando estado es ALTA
     */
    public void testIsEnAlta() {
        Afiliado afiliado = new Afiliado();
        afiliado.setEstado("ALTA");
        assertTrue("isEnAlta debe retornar true para estado ALTA",
                afiliado.isEnAlta());
    }

    /**
     * Test: isEnAlta devuelve false cuando estado es BAJA
     */
    public void testIsEnBaja() {
        Afiliado afiliado = new Afiliado();
        afiliado.setEstado("BAJA");
        assertFalse("isEnAlta debe retornar false para estado BAJA",
                afiliado.isEnAlta());
    }

    /**
     * Test: validación NSS del afiliado
     */
    public void testNssAfiliadoValido() {
        String nssValido = "281234567890";
        assertTrue("NSS del afiliado de prueba debe ser valido",
                NssValidator.esValido(nssValido));
    }

    /**
     * Test: el NSS del afiliado tiene longitud 12
     */
    public void testLongitudNss() {
        Afiliado afiliado = new Afiliado();
        afiliado.setNss("281234567890");
        assertEquals("El NSS debe tener 12 caracteres",
                12, afiliado.getNss().length());
    }
}
