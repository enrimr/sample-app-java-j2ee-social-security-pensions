package com.segsocial.giss.cotizaciones.ejb;

import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import javax.ejb.CreateException;
import com.segsocial.giss.cotizaciones.dao.CotizacionDAO;
import com.segsocial.giss.cotizaciones.model.Cotizacion;
import org.apache.log4j.Logger;
import java.util.List;
import java.math.BigDecimal;

/**
 * EJB Stateless Session Bean para la gestión de cotizaciones.
 * Gestiona el historial laboral y las bases de cotización de los afiliados.
 *
 * JNDI: giss/CotizacionBean/local
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class CotizacionBean implements SessionBean {

    private static final Logger log = Logger.getLogger(CotizacionBean.class);

    private SessionContext ctx;
    private CotizacionDAO cotizacionDAO;

    // -------------------------------------------------------------------------
    // Lifecycle EJB 2.x
    // -------------------------------------------------------------------------

    public void ejbCreate() throws CreateException {
        cotizacionDAO = new CotizacionDAO();
        log.debug("CotizacionBean creado");
    }

    public void ejbRemove() {}
    public void ejbActivate() {}
    public void ejbPassivate() {}

    public void setSessionContext(SessionContext ctx) {
        this.ctx = ctx;
    }

    // -------------------------------------------------------------------------
    // Métodos de negocio
    // -------------------------------------------------------------------------

    /**
     * Registra un nuevo período de cotización para un afiliado.
     *
     * @param cotizacion Datos del período de cotización
     */
    public void registrarCotizacion(Cotizacion cotizacion) {
        log.info("Registrando cotizacion para NSS=" + cotizacion.getNss()
                + " periodo=" + cotizacion.getPeriodoDesde());
        cotizacion.setUsuarioCreacion("SISTEMA");
        cotizacion.setFechaCreacion(new java.util.Date());
        cotizacionDAO.save(cotizacion);
        log.debug("Cotizacion registrada con id=" + cotizacion.getId());
    }

    /**
     * Obtiene el historial completo de cotizaciones de un afiliado.
     *
     * @param nss Número de Seguridad Social del afiliado
     * @return Lista de cotizaciones ordenadas por periodo descendente
     */
    public List obtenerHistorialAfiliado(String nss) {
        log.debug("Consultando historial cotizaciones NSS=" + nss);
        return cotizacionDAO.findByNss(nss);
    }

    /**
     * Calcula el total de meses cotizados de un afiliado.
     * Necesario para determinar el derecho a pensión.
     *
     * @param nss Número de Seguridad Social
     * @return Número total de meses cotizados
     */
    public int contarMesesCotizados(String nss) {
        log.debug("Calculando meses cotizados para NSS=" + nss);
        int meses = cotizacionDAO.contarMesesCotizados(nss);
        log.info("Total meses cotizados NSS=" + nss + ": " + meses);
        return meses;
    }

    /**
     * Suma las bases de contingencias comunes de los últimos 180 meses.
     * Esta suma es el denominador del cálculo de la base reguladora
     * para la pensión de jubilación (se divide entre 210 para obtener la mensual).
     *
     * @param nss Número de Seguridad Social
     * @return Suma de bases de contingencias comunes (últimos 180 meses)
     */
    public BigDecimal sumarBasesUltimos180Meses(String nss) {
        log.debug("Sumando bases CC ultimos 180 meses para NSS=" + nss);
        BigDecimal suma = cotizacionDAO.sumarBasesCCUltimos180Meses(nss);
        log.info("Suma bases CC NSS=" + nss + ": " + suma);
        return suma;
    }

    /**
     * Obtiene las cotizaciones asociadas a un empleador (CCC).
     *
     * @param ccc Código Cuenta de Cotización del empleador
     * @return Lista de cotizaciones
     */
    public List obtenerCotizacionesPorEmpleador(String ccc) {
        log.debug("Consultando cotizaciones del empleador CCC=" + ccc);
        return cotizacionDAO.findByCcc(ccc);
    }

    /**
     * Obtiene cotizaciones dentro de un rango de períodos.
     *
     * @param periodoDesde Periodo inicial (yyyy-MM)
     * @param periodoHasta Periodo final (yyyy-MM)
     * @return Lista de cotizaciones en el rango
     */
    public List obtenerCotizacionesPorPeriodo(String periodoDesde, String periodoHasta) {
        log.debug("Consultando cotizaciones desde=" + periodoDesde + " hasta=" + periodoHasta);
        return cotizacionDAO.findByPeriodo(periodoDesde, periodoHasta);
    }
}
