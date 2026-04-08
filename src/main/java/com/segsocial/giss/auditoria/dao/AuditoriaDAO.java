package com.segsocial.giss.auditoria.dao;

import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.auditoria.model.AuditoriaRegistro;
import org.apache.log4j.Logger;
import java.util.Date;
import java.util.List;

/**
 * DAO para registros de auditoría.
 * Los registros de auditoría son inmutables (solo inserción).
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class AuditoriaDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(AuditoriaDAO.class);

    /**
     * Persiste un nuevo registro de auditoría.
     *
     * @param registro Registro de auditoría a guardar
     */
    public void save(AuditoriaRegistro registro) {
        getSession().save(registro);
    }

    /**
     * Consulta registros de auditoría en un rango de fechas.
     *
     * @param fechaDesde Fecha de inicio
     * @param fechaHasta Fecha de fin
     * @return Lista de registros en el rango
     */
    public List findByFechas(Date fechaDesde, Date fechaHasta) {
        String hql = "FROM AuditoriaRegistro a "
                + "WHERE a.fechaAccion BETWEEN :desde AND :hasta "
                + "ORDER BY a.fechaAccion DESC";
        return ejecutarConsulta(hql, new Object[]{"desde", fechaDesde, "hasta", fechaHasta});
    }

    /**
     * Consulta registros de un usuario concreto.
     *
     * @param login Login del usuario
     * @return Lista de registros
     */
    public List findByLogin(String login) {
        String hql = "FROM AuditoriaRegistro a WHERE a.login = :login "
                + "ORDER BY a.fechaAccion DESC";
        return ejecutarConsulta(hql, new Object[]{"login", login});
    }

    /**
     * Consulta registros que afectan a un NSS concreto.
     *
     * @param nss NSS del afiliado
     * @return Lista de registros
     */
    public List findByNss(String nss) {
        String hql = "FROM AuditoriaRegistro a WHERE a.nssAfectado = :nss "
                + "ORDER BY a.fechaAccion DESC";
        return ejecutarConsulta(hql, new Object[]{"nss", nss});
    }

    /**
     * Consulta registros por tipo de acción.
     *
     * @param accion Código de acción
     * @return Lista de registros
     */
    public List findByAccion(String accion) {
        String hql = "FROM AuditoriaRegistro a WHERE a.accion = :accion "
                + "ORDER BY a.fechaAccion DESC";
        return ejecutarConsulta(hql, new Object[]{"accion", accion});
    }

    /**
     * Consulta los últimos N registros para el panel de auditoría.
     *
     * @param limite Número máximo de registros a retornar
     * @return Lista de los últimos registros
     */
    public List findUltimos(int limite) {
        String hql = "FROM AuditoriaRegistro a ORDER BY a.fechaAccion DESC";
        return ejecutarConsultaPaginada(hql, new Object[]{}, 0, limite);
    }

    /**
     * Cuenta el número de accesos fallidos de una IP en la última hora.
     * Útil para detección de ataques de fuerza bruta.
     *
     * @param ipOrigen IP a verificar
     * @return Número de intentos fallidos
     */
    public int contarAccesosFallidosPorIp(String ipOrigen) {
        Date unaHoraAtras = new Date(System.currentTimeMillis() - 3600000L);
        String hql = "SELECT COUNT(*) FROM AuditoriaRegistro a "
                + "WHERE a.accion = '" + AuditoriaRegistro.ACCION_LOGIN_FALLIDO + "' "
                + "AND a.ipOrigen = :ip "
                + "AND a.fechaAccion >= :desde";
        List resultados = ejecutarConsulta(hql,
                new Object[]{"ip", ipOrigen, "desde", unaHoraAtras});
        if (!resultados.isEmpty()) {
            return ((Number) resultados.get(0)).intValue();
        }
        return 0;
    }
}
