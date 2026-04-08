package com.segsocial.giss.pagos.dao;

import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.pagos.model.Pago;
import org.apache.log4j.Logger;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * DAO para operaciones de persistencia de la entidad Pago.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PagoDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(PagoDAO.class);

    public Long guardar(Pago pago) {
        log.debug("Persistiendo pago - NSS: " + pago.getNss() + ", periodo: " + pago.getPeriodoNomina());
        return (Long) getSession().save(pago);
    }

    public void actualizar(Pago pago) {
        getSession().update(pago);
    }

    /**
     * Busca pagos de un afiliado en un rango de fechas.
     */
    public List findPorNssYPeriodo(String nss, Date desde, Date hasta) {
        StringBuffer hql = new StringBuffer(
            "FROM Pago p WHERE p.nss = :nss");

        if (desde != null) hql.append(" AND p.fechaPago >= :desde");
        if (hasta != null) hql.append(" AND p.fechaPago <= :hasta");
        hql.append(" ORDER BY p.fechaPago DESC");

        org.hibernate.Query q = getSession().createQuery(hql.toString());
        q.setString("nss", nss);
        if (desde != null) q.setDate("desde", desde);
        if (hasta != null) q.setDate("hasta", hasta);

        return q.list();
    }

    /**
     * Busca pagos pendientes de un periodo de nomina.
     */
    public List findPendientesPorPeriodo(String periodo) {
        return getSession().createQuery(
            "FROM Pago p WHERE p.estado = 'PENDIENTE' AND p.periodoNomina = :periodo ORDER BY p.nss")
            .setString("periodo", periodo)
            .list();
    }

    /**
     * Busca pagos rechazados (para reintento manual).
     */
    public List findRechazados() {
        return getSession().createQuery(
            "FROM Pago p WHERE p.estado = 'RECHAZADO' ORDER BY p.fechaProcesado DESC")
            .list();
    }

    /**
     * Verifica si ya existe un pago para una pension en un periodo dado.
     */
    public boolean existePagoParaPeriodo(String nss, Long pensionId, String periodo) {
        Long count = (Long) getSession().createQuery(
            "SELECT COUNT(p) FROM Pago p WHERE p.nss = :nss AND p.pensionId = :pensionId " +
            "AND p.periodoNomina = :periodo AND p.estado != 'RECHAZADO'")
            .setString("nss", nss)
            .setLong("pensionId", pensionId.longValue())
            .setString("periodo", periodo)
            .uniqueResult();
        return count != null && count.longValue() > 0;
    }

    /**
     * Suma el total pagado en un periodo (para conciliacion bancaria).
     */
    public BigDecimal sumarPagadoPorPeriodo(String periodo) {
        BigDecimal suma = (BigDecimal) getSession().createQuery(
            "SELECT SUM(p.importeNeto) FROM Pago p WHERE p.periodoNomina = :periodo AND p.estado = 'PROCESADO'")
            .setString("periodo", periodo)
            .uniqueResult();
        return suma != null ? suma : BigDecimal.ZERO;
    }

    /**
     * Obtiene pagos para conciliacion bancaria (procesados sin confirmar).
     */
    public List findParaConciliacion(String periodo) {
        return getSession().createQuery(
            "FROM Pago p WHERE p.estado = 'PROCESADO' AND p.periodoNomina = :periodo " +
            "ORDER BY p.ibanDestino")
            .setString("periodo", periodo)
            .list();
    }
}
