package com.segsocial.giss.notificaciones.dao;

import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.notificaciones.model.Notificacion;
import org.apache.log4j.Logger;
import java.util.Date;
import java.util.List;

/**
 * DAO para la entidad Notificacion.
 * Gestiona el historial de notificaciones y los reintentos de envío.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class NotificacionDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(NotificacionDAO.class);

    public void save(Notificacion notificacion) {
        getSession().save(notificacion);
    }

    public void update(Notificacion notificacion) {
        getSession().update(notificacion);
    }

    public Notificacion findById(Long id) {
        return (Notificacion) getSession().get(Notificacion.class, id);
    }

    /**
     * Obtiene todas las notificaciones pendientes de envío cuyo
     * próximo intento ya ha llegado.
     *
     * @return Lista de notificaciones pendientes
     */
    public List findPendientes() {
        String hql = "FROM Notificacion n "
                + "WHERE n.estadoEnvio = 'PENDIENTE' "
                + "AND n.proximoIntento <= :ahora "
                + "AND n.intentos < 3 "
                + "ORDER BY n.proximoIntento ASC";
        return ejecutarConsulta(hql, new Object[]{"ahora", new Date()});
    }

    /**
     * Obtiene el historial de notificaciones de un afiliado.
     *
     * @param nss NSS del afiliado
     * @return Lista de notificaciones
     */
    public List findByNss(String nss) {
        String hql = "FROM Notificacion n WHERE n.nss = :nss ORDER BY n.fechaCreacion DESC";
        return ejecutarConsulta(hql, new Object[]{"nss", nss});
    }

    /**
     * Obtiene notificaciones de un tipo concreto en un rango de fechas.
     *
     * @param tipo       Tipo de notificación
     * @param fechaDesde Fecha de inicio
     * @param fechaHasta Fecha de fin
     * @return Lista de notificaciones
     */
    public List findByTipoYFecha(String tipo, Date fechaDesde, Date fechaHasta) {
        String hql = "FROM Notificacion n "
                + "WHERE n.tipoNotificacion = :tipo "
                + "AND n.fechaCreacion BETWEEN :desde AND :hasta "
                + "ORDER BY n.fechaCreacion DESC";
        List params = new java.util.ArrayList();
        // HQL namedParams via array alternada nombre/valor
        Object[] paramArray = new Object[]{"tipo", tipo, "desde", fechaDesde, "hasta", fechaHasta};
        return ejecutarConsulta(hql, paramArray);
    }

    /**
     * Cuenta el total de notificaciones enviadas en un período.
     *
     * @param fechaDesde Fecha de inicio
     * @param fechaHasta Fecha de fin
     * @return Número de notificaciones enviadas
     */
    public int contarEnviadasEnPeriodo(Date fechaDesde, Date fechaHasta) {
        String hql = "SELECT COUNT(*) FROM Notificacion n "
                + "WHERE n.estadoEnvio = 'ENVIADA' "
                + "AND n.fechaEnvio BETWEEN :desde AND :hasta";
        List resultados = ejecutarConsulta(hql,
                new Object[]{"desde", fechaDesde, "hasta", fechaHasta});
        if (!resultados.isEmpty()) {
            return ((Number) resultados.get(0)).intValue();
        }
        return 0;
    }
}
