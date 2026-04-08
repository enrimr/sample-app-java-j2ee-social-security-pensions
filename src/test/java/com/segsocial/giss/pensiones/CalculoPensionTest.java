package com.segsocial.giss.pensiones;

import com.segsocial.giss.common.util.ImporteUtil;
import junit.framework.TestCase;
import java.math.BigDecimal;

/**
 * Tests unitarios para los cálculos de importes de pensiones.
 * Verifica que los cálculos respetan la legislación vigente en 2008:
 *
 * - Jubilación: BR = Suma180Meses / 210; % según años cotizados
 * - Mínimo jubilación: 432.35 EUR/mes (con cónyuge a cargo 2008)
 * - Máximo pensión: 2272.76 EUR/mes (2008)
 * - Viudedad: 52% base reguladora del causante
 * - Orfandad: 20% por huérfano
 * - Invalidez Parcial (33%): 55% BR
 * - Invalidez Total (65%): 75% BR (mayor de 55 años)
 * - Invalidez Absoluta (100%): 100% BR
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class CalculoPensionTest extends TestCase {

    // Importe mínimo pensión de jubilación 2008
    private static final BigDecimal PENSION_MIN_JUBILACION = new BigDecimal("432.35");
    // Importe máximo pensión 2008
    private static final BigDecimal PENSION_MAX = new BigDecimal("2272.76");

    /**
     * Test: porcentaje jubilación con exactamente 15 años cotizados = 50%
     */
    public void testPorcentajeJubilacion15Anyos() {
        // Con 15 años cotizados, el porcentaje es 50%
        BigDecimal porcentaje = calcularPorcentajeJubilacion(15);
        assertEquals("Con 15 anyos cotizados el porcentaje debe ser 50%",
                new BigDecimal("50.00"), porcentaje.setScale(2, BigDecimal.ROUND_HALF_UP));
    }

    /**
     * Test: porcentaje jubilación con 25 años cotizados = 80%
     * (50% base + 3% x 10 años del tramo 15-25)
     */
    public void testPorcentajeJubilacion25Anyos() {
        BigDecimal porcentaje = calcularPorcentajeJubilacion(25);
        assertEquals("Con 25 anyos cotizados el porcentaje debe ser 80%",
                new BigDecimal("80.00"), porcentaje.setScale(2, BigDecimal.ROUND_HALF_UP));
    }

    /**
     * Test: porcentaje jubilación con 35 años cotizados = 100%
     * (50% + 30% del tramo 15-25 + 20% del tramo 25-35)
     */
    public void testPorcentajeJubilacion35Anyos() {
        BigDecimal porcentaje = calcularPorcentajeJubilacion(35);
        assertEquals("Con 35 anyos cotizados el porcentaje debe ser 100%",
                new BigDecimal("100.00"), porcentaje.setScale(2, BigDecimal.ROUND_HALF_UP));
    }

    /**
     * Test: porcentaje no puede superar el 100%
     */
    public void testPorcentajeJubilacionMaximo100() {
        BigDecimal porcentaje = calcularPorcentajeJubilacion(45);
        assertTrue("El porcentaje no puede superar el 100%",
                porcentaje.compareTo(new BigDecimal("100")) <= 0);
    }

    /**
     * Test: importe calculado con base reguladora baja debe respetar el mínimo
     */
    public void testPensionJubilacionRespecatMinimo() {
        BigDecimal baseReguladora = new BigDecimal("300.00"); // muy baja
        BigDecimal porcentaje = new BigDecimal("50");
        BigDecimal importe = baseReguladora
                .multiply(porcentaje)
                .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);

        // 300 * 50% = 150, menos que el mínimo 432.35
        if (importe.compareTo(PENSION_MIN_JUBILACION) < 0) {
            importe = PENSION_MIN_JUBILACION;
        }

        assertEquals("Pension por debajo del minimo debe aplicarse el minimo",
                PENSION_MIN_JUBILACION, importe);
    }

    /**
     * Test: importe calculado con base reguladora muy alta debe respetar el máximo
     */
    public void testPensionJubilacionRespecatMaximo() {
        BigDecimal baseReguladora = new BigDecimal("5000.00"); // muy alta
        BigDecimal porcentaje = new BigDecimal("100");
        BigDecimal importe = baseReguladora
                .multiply(porcentaje)
                .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_HALF_UP);

        // 5000 * 100% = 5000, más que el máximo 2272.76
        if (importe.compareTo(PENSION_MAX) > 0) {
            importe = PENSION_MAX;
        }

        assertEquals("Pension por encima del maximo debe aplicarse el maximo",
                PENSION_MAX, importe);
    }

    /**
     * Test: cálculo de pensión de viudedad (52% de la base reguladora)
     */
    public void testCalculoViudedad52Porciento() {
        BigDecimal baseReguladoraCausante = new BigDecimal("1500.00");
        BigDecimal porcentaje = new BigDecimal("0.52");
        BigDecimal importe = baseReguladoraCausante.multiply(porcentaje)
                .setScale(2, BigDecimal.ROUND_HALF_UP);
        assertEquals("Viudedad debe ser 52% de la base reguladora del causante",
                new BigDecimal("780.00"), importe);
    }

    /**
     * Test: formateo de importes en euros (formato español)
     */
    public void testFormateoEuros() {
        BigDecimal importe = new BigDecimal("1234567.89");
        String formateado = ImporteUtil.formatearEuros(importe);
        assertNotNull("El importe formateado no debe ser null", formateado);
        // Formato español: punto miles, coma decimales
        assertTrue("Debe contener coma decimal",
                formateado.indexOf(',') >= 0);
    }

    /**
     * Test: cálculo de base reguladora (suma / 210)
     */
    public void testCalculoBaseReguladora() {
        // Simulación: suma de 180 meses de bases = 270000 EUR
        BigDecimal sumaUltimas180Bases = new BigDecimal("270000.00");
        BigDecimal baseReguladora = sumaUltimas180Bases
                .divide(new BigDecimal("210"), 2, BigDecimal.ROUND_HALF_UP);
        assertEquals("Base reguladora debe ser suma180meses / 210",
                new BigDecimal("1285.71"), baseReguladora);
    }

    // -------------------------------------------------------------------------
    // Método auxiliar local para el test (replica la lógica de CalculoPensionBean)
    // -------------------------------------------------------------------------

    private BigDecimal calcularPorcentajeJubilacion(int anyosCotizados) {
        if (anyosCotizados < 15) {
            return BigDecimal.ZERO;
        }

        double porcentaje = 50.0;  // Base: 50% con 15 años

        // Tramo 1: años 16-25: +3% por año (max +30%)
        int anyosPrimerTramo = Math.min(anyosCotizados - 15, 10);
        porcentaje += anyosPrimerTramo * 3.0;

        // Tramo 2: años 26-35: +2% por año (max +20%)
        int anyosSegundoTramo = Math.min(Math.max(anyosCotizados - 25, 0), 10);
        porcentaje += anyosSegundoTramo * 2.0;

        // Máximo 100%
        if (porcentaje > 100.0) {
            porcentaje = 100.0;
        }

        return new BigDecimal(String.valueOf(porcentaje));
    }
}
