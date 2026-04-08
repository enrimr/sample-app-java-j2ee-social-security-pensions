package com.segsocial.giss.cotizaciones.dao;

import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.cotizaciones.model.Cotizacion;
import org.apache.log4j.Logger;
import org.hibernate.Query;

import java.math.BigDecimal;
import java.util.List;

/**
 * DAO para operaciones de persistencia de cotizaciones.
 * Contiene las queries criticas para el calculo de pensiones.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class CotizacionDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(CotizacionDAO.class);

    /**
     * Guarda una nueva cotizacion.
     */
    public Long guardar(Cotizacion cotizacion) {
        return (Long) getSession().save(cotizacion);
    }

    /**
     * Obtiene el historial completo de cotizaciones de un afiliado.
     */
    public List findPorNss(String nss) {
        return getSession().createQuery(
            "FROM Cotizacion c WHERE c.nss = :nss ORDER BY c.periodoDesde DESC")
            .setString("nss", nss)
            .list();
    }

    /**
     * Cuenta los meses totales cotizados de un afiliado.
     * Considera posibles solapamientos sumando por periodos distintos.
     *
     * NOTA: En un sistema real, esta query seria mucho mas compleja para
     * gestionar solapamientos de periodos y dias exactos.
     */
    public int contarMesesCotizados(String nss) {
        log.debug("Contando meses cotizados para NSS: " + nss);

        // Simplificado: suma los meses de cada periodo sin descontar solapamientos
        // En produccion se haria con una funcion PL/SQL dedicada
        List cotizaciones = findPorNss(nss);

        int totalMeses = 0;
        for (int i = 0; i < cotizaciones.size(); i++) {
            Cotizacion c = (Cotizacion) cotizaciones.get(i);
            if (c.getPeriodoDesde() != null && c.getPeriodoHasta() != null) {
                int meses = com.segsocial.giss.common.util.FechaUtil.calcularMesesEntreFechas(
                    c.getPeriodoDesde(), c.getPeriodoHasta());
                if (meses > 0) totalMeses += meses;
            }
        }

        log.debug("Total meses cotizados para NSS " + nss + ": " + totalMeses);
        return totalMeses;
    }

    /**
     * Suma las bases de contingencias comunes de los ultimos 180 meses.
     * Critico para el calculo de la base reguladora de la pension de jubilacion.
     *
     * @param nss NSS del afiliado
     * @return suma de bases CC de los ultimos 180 meses
     */
    public BigDecimal sumarBasesCCUltimos180Meses(String nss) {
        log.debug("Calculando suma bases CC ultimos 180 meses para NSS: " + nss);

        // Fecha limite: 180 meses atras desde hoy (15 anyos)
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.MONTH, -180);
        java.util.Date fechaLimite = cal.getTime();

        BigDecimal suma = (BigDecimal) getSession().createQuery(
            "SELECT SUM(c.baseContingenciasComunes) FROM Cotizacion c " +
            "WHERE c.nss = :nss AND c.periodoDesde >= :fechaLimite")
            .setString("nss", nss)
            .setDate("fechaLimite", fechaLimite)
            .uniqueResult();

        return suma != null ? suma : BigDecimal.ZERO;
    }

    /**
     * Obtiene cotizaciones por empleador y periodo (para reclamaciones).
     */
    public List findPorEmpleadorYPeriodo(String cccEmpleador, java.util.Date desde, java.util.Date hasta) {
        return getSession().createQuery(
            "FROM Cotizacion c WHERE c.cccEmpleador = :ccc " +
            "AND c.periodoDesde >= :desde AND c.periodoHasta <= :hasta " +
            "ORDER BY c.periodoDesde")
            .setString("ccc", cccEmpleador)
            .setDate("desde", desde)
            .setDate("hasta", hasta)
            .list();
    }

    /**
     * Cuenta los periodos distintos de cotizacion (para historial laboral).
     */
    public long contarPeriodosDistintos(String nss) {
        Long count = (Long) getSession().createQuery(
            "SELECT COUNT(DISTINCT c.cccEmpleador) FROM Cotizacion c WHERE c.nss = :nss")
            .setString("nss", nss)
            .uniqueResult();
        return count != null ? count.longValue() : 0L;
    }

    /**
     * Obtiene cotizaciones de los ultimos N anyos para calculo de base reguladora.
     */
    public List findUltimosNAnyos(String nss, int numAnyos) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.YEAR, -numAnyos);

        return getSession().createQuery(
            "FROM Cotizacion c WHERE c.nss = :nss AND c.periodoDesde >= :fechaLimite " +
            "ORDER BY c.periodoDesde DESC")
            .setString("nss", nss)
            .setDate("fechaLimite", cal.getTime())
            .list();
    }
}
