package com.segsocial.giss.pensiones.dao;

import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.pensiones.model.Pension;
import org.apache.log4j.Logger;
import org.hibernate.Query;

import java.util.List;

/**
 * DAO para operaciones de persistencia de la entidad Pension.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PensionDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(PensionDAO.class);

    /**
     * Persiste una nueva pension.
     */
    public Long guardar(Pension pension) {
        log.debug("Guardando nueva pension para NSS: " + pension.getNss());
        return (Long) getSession().save(pension);
    }

    /**
     * Actualiza una pension existente.
     */
    public void actualizar(Pension pension) {
        log.debug("Actualizando pension ID: " + pension.getId());
        getSession().update(pension);
    }

    /**
     * Busca todas las pensiones de un afiliado.
     */
    public List findPorNss(String nss) {
        return getSession().createQuery(
            "FROM Pension p WHERE p.nss = :nss ORDER BY p.fechaSolicitud DESC")
            .setString("nss", nss)
            .list();
    }

    /**
     * Busca pensiones de un afiliado por tipo.
     */
    public List findPorNssYTipo(String nss, String tipoPension) {
        return getSession().createQuery(
            "FROM Pension p WHERE p.nss = :nss AND p.tipoPension = :tipo")
            .setString("nss", nss)
            .setString("tipo", tipoPension)
            .list();
    }

    /**
     * Busca pensiones por estado con paginacion.
     */
    public List findPorEstado(String estado, int firstResult, int maxResults) {
        return getSession().createQuery(
            "FROM Pension p WHERE p.estado = :estado ORDER BY p.fechaSolicitud ASC")
            .setString("estado", estado)
            .setFirstResult(firstResult)
            .setMaxResults(maxResults)
            .list();
    }

    /**
     * Obtiene todas las pensiones aprobadas (para proceso de nomina batch).
     */
    public List findPensionesAprobadas() {
        log.debug("Obteniendo pensiones aprobadas para nomina");
        return getSession().createQuery(
            "FROM Pension p WHERE p.estado = 'APROBADA' ORDER BY p.nss")
            .list();
    }

    /**
     * Cuenta pensiones por tipo.
     */
    public long contarPorTipo(String tipoPension) {
        Long count = (Long) getSession().createQuery(
            "SELECT COUNT(p) FROM Pension p WHERE p.tipoPension = :tipo AND p.estado = 'APROBADA'")
            .setString("tipo", tipoPension)
            .uniqueResult();
        return count != null ? count.longValue() : 0L;
    }

    /**
     * Calcula la suma de importes mensuales activos (para presupuesto batch).
     */
    public java.math.BigDecimal sumarImportesActivos() {
        java.math.BigDecimal suma = (java.math.BigDecimal) getSession().createQuery(
            "SELECT SUM(p.importeMensual) FROM Pension p WHERE p.estado = 'APROBADA'")
            .uniqueResult();
        return suma != null ? suma : java.math.BigDecimal.ZERO;
    }

    /**
     * Busca pensiones por rango de fecha de solicitud.
     */
    public List findPorFechas(java.util.Date desde, java.util.Date hasta) {
        return getSession().createQuery(
            "FROM Pension p WHERE p.fechaSolicitud BETWEEN :desde AND :hasta ORDER BY p.fechaSolicitud")
            .setDate("desde", desde)
            .setDate("hasta", hasta)
            .list();
    }
}
