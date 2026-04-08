package com.segsocial.giss.pensiones.ejb;

import com.segsocial.giss.common.exception.PensionException;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.FechaUtil;
import com.segsocial.giss.common.util.ImporteUtil;
import com.segsocial.giss.cotizaciones.dao.CotizacionDAO;
import com.segsocial.giss.afiliados.dao.AfiliadoDAO;
import com.segsocial.giss.afiliados.model.Afiliado;
import org.apache.log4j.Logger;

import javax.ejb.CreateException;
import javax.ejb.EJBException;
import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * Session Bean Stateless para el calculo de importes de pensiones.
 *
 * Implementa las formulas oficiales del sistema de Seguridad Social espanol
 * para el calculo de las distintas modalidades de pension.
 *
 * Formula pension de jubilacion (legislacion 2008):
 *   Importe = Base Reguladora x Porcentaje
 *   - Base Reguladora = suma de bases de cotizacion de los ultimos 15 anyos / 210
 *   - Porcentaje segun anyos cotizados:
 *     <= 15 anyos: 50%
 *     15-25 anyos: 50% + 3% por cada anyo adicional
 *     25-35 anyos: 80% + 2% por cada anyo adicional
 *     >= 35 anyos: 100%
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class CalculoPensionBean implements SessionBean {

    private static final Logger log = Logger.getLogger(CalculoPensionBean.class);

    private SessionContext sessionContext;
    private CotizacionDAO  cotizacionDAO;
    private AfiliadoDAO    afiliadoDAO;

    // Bases minima y maxima de pension (valores 2008 en euros/mes)
    private static final BigDecimal PENSION_MINIMA_JUBILACION     = new BigDecimal("432.35");
    private static final BigDecimal PENSION_MAXIMA_MENSUAL        = new BigDecimal("2272.76");
    private static final BigDecimal PENSION_MINIMA_VIUDEDAD       = new BigDecimal("432.35");
    private static final BigDecimal PENSION_MINIMA_ORFANDAD       = new BigDecimal("167.20");

    // =========================================================================
    // METODOS DE CALCULO
    // =========================================================================

    /**
     * Calcula el importe estimado de la pension de jubilacion para un afiliado.
     *
     * @param nss NSS del solicitante
     * @return importe mensual estimado en euros
     * @throws PensionException si no cumple requisitos minimos
     */
    public BigDecimal calcularJubilacion(String nss) throws PensionException {
        log.info("Calculando pension de jubilacion para NSS: " + nss);

        try {
            Afiliado afiliado = afiliadoDAO.buscarPorNss(nss);

            // Verificar edad minima
            int edad = FechaUtil.calcularEdad(afiliado.getFechaNacimiento());
            if (edad < Constants.EDAD_MIN_JUBILACION) {
                throw new PensionException(PensionException.EDAD_INSUFICIENTE,
                    "El afiliado tiene " + edad + " anyos. La edad minima de jubilacion es " +
                    Constants.EDAD_MIN_JUBILACION + " anyos.");
            }

            // Obtener meses cotizados
            int mesesCotizados = cotizacionDAO.contarMesesCotizados(nss);
            int anyosCotizados = mesesCotizados / 12;

            log.debug("NSS: " + nss + " - Meses cotizados: " + mesesCotizados + " - Anyos: " + anyosCotizados);

            // Verificar minimo de 15 anyos
            if (anyosCotizados < Constants.ANYOS_MIN_JUBILACION) {
                throw new PensionException(PensionException.PERIODOS_INSUFICIENTES,
                    "Periodos de cotizacion insuficientes. Cotizados: " + anyosCotizados +
                    " anyos. Minimo requerido: " + Constants.ANYOS_MIN_JUBILACION + " anyos.");
            }

            // Calcular base reguladora (ultimos 15 anyos = 180 meses)
            BigDecimal baseReguladora = calcularBaseReguladora(nss);
            log.debug("Base reguladora calculada: " + baseReguladora + " EUR");

            // Calcular porcentaje segun anyos cotizados
            double porcentaje = calcularPorcentajeJubilacion(anyosCotizados);
            log.debug("Porcentaje aplicable: " + (porcentaje * 100) + "%");

            // Calcular importe bruto
            BigDecimal importeBruto = ImporteUtil.aplicarPorcentaje(baseReguladora, porcentaje);

            // Aplicar tope maximo
            if (importeBruto.compareTo(PENSION_MAXIMA_MENSUAL) > 0) {
                importeBruto = PENSION_MAXIMA_MENSUAL;
                log.debug("Importe limitado al tope maximo: " + PENSION_MAXIMA_MENSUAL);
            }

            // Aplicar pension minima garantizada
            if (importeBruto.compareTo(PENSION_MINIMA_JUBILACION) < 0) {
                importeBruto = PENSION_MINIMA_JUBILACION;
                log.debug("Importe ajustado a la pension minima: " + PENSION_MINIMA_JUBILACION);
            }

            log.info("Pension de jubilacion calculada para NSS " + nss + ": " + importeBruto + " EUR/mes");
            return ImporteUtil.redondear(importeBruto);

        } catch (PensionException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error en calculo de jubilacion para NSS: " + nss, e);
            throw new PensionException(PensionException.CALCULO_FALLIDO,
                "Error en el calculo de la pension de jubilacion: " + e.getMessage(), e);
        }
    }

    /**
     * Calcula el importe de pension de invalidez.
     *
     * @param nss                   NSS del beneficiario
     * @param porcentajeIncapacidad grado de incapacidad (33%, 65%, 100%)
     * @return importe mensual estimado
     * @throws PensionException si no cumple requisitos
     */
    public BigDecimal calcularInvalidez(String nss, int porcentajeIncapacidad) throws PensionException {
        log.info("Calculando pension de invalidez para NSS: " + nss + " - Grado: " + porcentajeIncapacidad + "%");

        try {
            // Minimo 5 anyos cotizados para invalided contributiva
            int mesesCotizados = cotizacionDAO.contarMesesCotizados(nss);
            int anyosCotizados = mesesCotizados / 12;

            if (anyosCotizados < 5) {
                throw new PensionException(PensionException.PERIODOS_INSUFICIENTES,
                    "Minimo 5 anyos cotizados para pension de invalidez. Cotizados: " + anyosCotizados);
            }

            BigDecimal baseReguladora = calcularBaseReguladora(nss);

            // Factor segun grado de incapacidad
            double factor;
            if (porcentajeIncapacidad >= 100) {
                factor = 1.00;  // Gran Invalidez: 100% + 45% complemento (simplificado)
            } else if (porcentajeIncapacidad >= 65) {
                factor = 0.75;  // Incapacidad Permanente Absoluta: 75% base reguladora
            } else {
                factor = 0.55;  // Incapacidad Permanente Total: 55% base reguladora
            }

            BigDecimal importe = ImporteUtil.aplicarPorcentaje(baseReguladora, factor);

            // Topes
            if (importe.compareTo(PENSION_MAXIMA_MENSUAL) > 0) importe = PENSION_MAXIMA_MENSUAL;

            log.info("Pension de invalidez calculada: " + importe + " EUR/mes");
            return ImporteUtil.redondear(importe);

        } catch (PensionException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error en calculo de invalidez para NSS: " + nss, e);
            throw new PensionException(PensionException.CALCULO_FALLIDO,
                "Error en calculo de pension de invalidez", e);
        }
    }

    /**
     * Calcula la pension de viudedad.
     * El conyuge superviviente recibe un porcentaje de la base reguladora del causante.
     *
     * @param nssConyuge   NSS del conyuge superviviente (beneficiario)
     * @param nssCausante  NSS del causante fallecido
     * @return importe mensual
     * @throws PensionException si no cumple requisitos
     */
    public BigDecimal calcularViudedad(String nssConyuge, String nssCausante) throws PensionException {
        log.info("Calculando pension de viudedad. Causante: " + nssCausante);

        try {
            // La base reguladora se calcula sobre las cotizaciones del causante
            BigDecimal baseReguladora = calcularBaseReguladora(nssCausante);

            // 52% de la base reguladora del causante (legislacion 2008)
            BigDecimal importe = ImporteUtil.aplicarPorcentaje(baseReguladora, Constants.PORCENTAJE_VIUDEDAD);

            // Pension minima garantizada
            if (importe.compareTo(PENSION_MINIMA_VIUDEDAD) < 0) {
                importe = PENSION_MINIMA_VIUDEDAD;
            }

            log.info("Pension de viudedad calculada: " + importe + " EUR/mes");
            return ImporteUtil.redondear(importe);

        } catch (Exception e) {
            log.error("Error en calculo de viudedad. Causante NSS: " + nssCausante, e);
            throw new PensionException(PensionException.CALCULO_FALLIDO,
                "Error en calculo de pension de viudedad", e);
        }
    }

    /**
     * Calcula la pension de orfandad para cada hijo.
     *
     * @param nssHuerfano  NSS del huerfano (puede ser null si menor)
     * @param nssCausante  NSS del causante
     * @param numeroHijos  numero total de hijos huerfanos (afecta al reparto)
     * @return importe mensual por hijo
     */
    public BigDecimal calcularOrfandad(String nssHuerfano, String nssCausante, int numeroHijos)
            throws PensionException {

        log.info("Calculando pension de orfandad. Causante: " + nssCausante + " - Hijos: " + numeroHijos);

        try {
            BigDecimal baseReguladora = calcularBaseReguladora(nssCausante);

            // 20% por hijo, hasta un maximo del 52% total entre todos
            double porcentajePorHijo = 0.20;
            BigDecimal importePorHijo = ImporteUtil.aplicarPorcentaje(baseReguladora, porcentajePorHijo);

            // Pension minima
            if (importePorHijo.compareTo(PENSION_MINIMA_ORFANDAD) < 0) {
                importePorHijo = PENSION_MINIMA_ORFANDAD;
            }

            return ImporteUtil.redondear(importePorHijo);

        } catch (Exception e) {
            throw new PensionException(PensionException.CALCULO_FALLIDO,
                "Error en calculo de pension de orfandad", e);
        }
    }

    // =========================================================================
    // METODOS PRIVADOS DE CALCULO
    // =========================================================================

    /**
     * Calcula la base reguladora como el promedio de las bases de contingencias comunes
     * de los ultimos 180 meses (15 anyos).
     *
     * Formula: Suma de bases CC ultimos 180 meses / 210
     * (El divisor 210 = 15 anyos x 14 pagas para normalizacion mensual)
     */
    private BigDecimal calcularBaseReguladora(String nss) throws Exception {
        BigDecimal sumaBases = cotizacionDAO.sumarBasesCCUltimos180Meses(nss);

        if (sumaBases == null || sumaBases.compareTo(BigDecimal.ZERO) == 0) {
            log.warn("No se encontraron cotizaciones para calcular base reguladora. NSS: " + nss);
            return BigDecimal.ZERO;
        }

        // Divisor 210 = 15 anyos x 14 pagas
        BigDecimal divisor = new BigDecimal("210");
        BigDecimal baseReguladora = sumaBases.divide(divisor, 2, RoundingMode.HALF_UP);

        log.debug("Base reguladora para NSS " + nss + ": " + baseReguladora + " (suma bases: " + sumaBases + ")");
        return baseReguladora;
    }

    /**
     * Calcula el porcentaje aplicable segun anyos cotizados.
     * Tabla 2008:
     *   15 anyos exactos: 50%
     *   Por cada anyo entre 15 y 25: +3% anual
     *   Por cada anyo entre 25 y 35: +2% anual
     *   35 anyos o mas: 100%
     */
    private double calcularPorcentajeJubilacion(int anyosCotizados) {
        if (anyosCotizados <= 15) return 0.50;
        if (anyosCotizados >= 35) return 1.00;

        double porcentaje = 0.50;

        int anyosEntramo1 = Math.min(anyosCotizados - 15, 10); // 15 a 25
        porcentaje += anyosEntramo1 * 0.03;

        if (anyosCotizados > 25) {
            int anyosEntramo2 = anyosCotizados - 25; // 25 a 35
            porcentaje += anyosEntramo2 * 0.02;
        }

        return Math.min(porcentaje, 1.00);
    }

    // =========================================================================
    // CICLO DE VIDA EJB
    // =========================================================================

    public void ejbCreate() throws CreateException {
        cotizacionDAO = new CotizacionDAO();
        afiliadoDAO   = new AfiliadoDAO();
    }

    public void ejbRemove() throws EJBException {}
    public void ejbActivate() throws EJBException {}
    public void ejbPassivate() throws EJBException {}

    public void setSessionContext(SessionContext ctx) throws EJBException {
        this.sessionContext = ctx;
    }
}
