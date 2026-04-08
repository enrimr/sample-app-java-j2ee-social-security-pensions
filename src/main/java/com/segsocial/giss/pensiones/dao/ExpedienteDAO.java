package com.segsocial.giss.pensiones.dao;

import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.pensiones.model.Expediente;
import org.apache.log4j.Logger;

import java.util.List;

/**
 * DAO para operaciones de persistencia de la entidad Expediente.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class ExpedienteDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(ExpedienteDAO.class);

    public Long guardar(Expediente expediente) {
        log.debug("Guardando expediente para NSS: " + expediente.getNss());
        return (Long) getSession().save(expediente);
    }

    public void actualizar(Expediente expediente) {
        getSession().update(expediente);
    }

    public Expediente buscarPorId(Long id) {
        return (Expediente) getSession().get(Expediente.class, id);
    }

    public List findPorNss(String nss) {
        return getSession().createQuery(
            "FROM Expediente e WHERE e.nss = :nss ORDER BY e.fechaApertura DESC")
            .setString("nss", nss)
            .list();
    }

    public List findPorEstado(String estado) {
        return getSession().createQuery(
            "FROM Expediente e WHERE e.estado = :estado ORDER BY e.fechaApertura ASC")
            .setString("estado", estado)
            .list();
    }

    public List findPendientesResolucion() {
        return getSession().createQuery(
            "FROM Expediente e WHERE e.estado IN ('ABIERTO', 'EN_TRAMITE') " +
            "ORDER BY e.fechaApertura ASC")
            .list();
    }

    public Expediente buscarPorNumero(String numeroExpediente) {
        return (Expediente) getSession().createQuery(
            "FROM Expediente e WHERE e.numeroExpediente = :numero")
            .setString("numero", numeroExpediente)
            .uniqueResult();
    }
}
