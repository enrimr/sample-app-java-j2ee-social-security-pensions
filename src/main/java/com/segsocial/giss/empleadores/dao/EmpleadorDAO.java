package com.segsocial.giss.empleadores.dao;

import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.empleadores.model.Empleador;
import org.apache.log4j.Logger;
import java.util.List;

/**
 * DAO para la entidad Empleador.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class EmpleadorDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(EmpleadorDAO.class);

    public void save(Empleador empleador) {
        getSession().save(empleador);
    }

    public void update(Empleador empleador) {
        getSession().update(empleador);
    }

    /**
     * Busca un empleador por su CCC (clave primaria).
     *
     * @param ccc Código Cuenta de Cotización
     * @return Empleador encontrado o null
     */
    public Empleador findByCcc(String ccc) {
        return (Empleador) getSession().get(Empleador.class, ccc);
    }

    /**
     * Busca un empleador por su NIF/CIF.
     *
     * @param nif NIF o CIF del empleador
     * @return Empleador encontrado o null
     */
    public Empleador findByNif(String nif) {
        String hql = "FROM Empleador e WHERE UPPER(e.nif) = UPPER(:nif)";
        List resultados = ejecutarConsulta(hql, new Object[]{"nif", nif});
        return resultados.isEmpty() ? null : (Empleador) resultados.get(0);
    }

    /**
     * Busca empleadores cuya razón social contiene el texto indicado.
     *
     * @param razonSocial Texto a buscar
     * @return Lista de empleadores que coinciden
     */
    public List findByRazonSocial(String razonSocial) {
        String hql = "FROM Empleador e WHERE UPPER(e.razonSocial) LIKE :patron "
                + "AND e.estado = 'ACTIVO' ORDER BY e.razonSocial";
        String patron = "%" + razonSocial.toUpperCase() + "%";
        return ejecutarConsulta(hql, new Object[]{"patron", patron});
    }

    /**
     * Obtiene todos los empleadores activos.
     *
     * @return Lista de empleadores activos
     */
    public List findAll() {
        String hql = "FROM Empleador e WHERE e.estado = 'ACTIVO' ORDER BY e.razonSocial";
        return ejecutarConsulta(hql, new Object[]{});
    }

    /**
     * Busca empleadores por código CNAE (sector de actividad).
     *
     * @param cnae Código CNAE
     * @return Lista de empleadores del sector
     */
    public List findByCnae(String cnae) {
        String hql = "FROM Empleador e WHERE e.cnae = :cnae AND e.estado = 'ACTIVO' "
                + "ORDER BY e.razonSocial";
        return ejecutarConsulta(hql, new Object[]{"cnae", cnae});
    }
}
