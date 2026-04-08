package com.segsocial.giss.afiliados.dao;

import com.segsocial.giss.afiliados.model.Afiliado;
import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.common.exception.AfiliadoNoEncontradoException;
import org.apache.log4j.Logger;
import org.hibernate.Query;

import java.util.List;

/**
 * DAO para operaciones de persistencia de la entidad Afiliado.
 * Usa Hibernate 3.x con el patron Session-per-Request mediante getCurrentSession().
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class AfiliadoDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(AfiliadoDAO.class);

    /**
     * Busca un afiliado por su Numero de Seguridad Social.
     *
     * @param nss NSS del afiliado (12 digitos)
     * @return el afiliado encontrado
     * @throws AfiliadoNoEncontradoException si no existe ningun afiliado con ese NSS
     */
    public Afiliado buscarPorNss(String nss) throws AfiliadoNoEncontradoException {
        log.debug("Buscando afiliado por NSS: " + nss);

        Query query = getSession().createQuery(
            "FROM Afiliado a WHERE a.nss = :nss");
        query.setString("nss", nss);
        query.setCacheable(true);

        Afiliado afiliado = (Afiliado) query.uniqueResult();

        if (afiliado == null) {
            throw new AfiliadoNoEncontradoException(nss);
        }

        return afiliado;
    }

    /**
     * Busca un afiliado por su NIF/NIE.
     *
     * @param nif NIF del ciudadano
     * @return el afiliado encontrado
     * @throws AfiliadoNoEncontradoException si no existe
     */
    public Afiliado buscarPorNif(String nif) throws AfiliadoNoEncontradoException {
        log.debug("Buscando afiliado por NIF: " + nif);

        Query query = getSession().createQuery(
            "FROM Afiliado a WHERE UPPER(a.nif) = UPPER(:nif)");
        query.setString("nif", nif);

        Afiliado afiliado = (Afiliado) query.uniqueResult();

        if (afiliado == null) {
            throw new AfiliadoNoEncontradoException(nif);
        }

        return afiliado;
    }

    /**
     * Busca afiliados por municipio de padron.
     *
     * @param municipio nombre del municipio (busqueda parcial)
     * @return lista de afiliados
     */
    public List buscarPorMunicipio(String municipio) {
        log.debug("Buscando afiliados en municipio: " + municipio);

        Query query = getSession().createQuery(
            "FROM Afiliado a WHERE UPPER(a.municipioPadron) LIKE UPPER(:municipio) " +
            "AND a.estado = 'ALTA' ORDER BY a.apellido1, a.apellido2, a.nombre");
        query.setString("municipio", "%" + municipio + "%");

        return query.list();
    }

    /**
     * Busca afiliados por nombre y/o apellidos (busqueda parcial).
     */
    public List buscarPorNombre(String nombre, String apellido1) {
        StringBuffer hql = new StringBuffer("FROM Afiliado a WHERE 1=1");

        if (nombre != null && nombre.trim().length() > 0) {
            hql.append(" AND UPPER(a.nombre) LIKE UPPER(:nombre)");
        }
        if (apellido1 != null && apellido1.trim().length() > 0) {
            hql.append(" AND UPPER(a.apellido1) LIKE UPPER(:apellido1)");
        }
        hql.append(" ORDER BY a.apellido1, a.nombre");

        Query query = getSession().createQuery(hql.toString());

        if (nombre != null && nombre.trim().length() > 0) {
            query.setString("nombre", "%" + nombre.trim() + "%");
        }
        if (apellido1 != null && apellido1.trim().length() > 0) {
            query.setString("apellido1", "%" + apellido1.trim() + "%");
        }

        return query.list();
    }

    /**
     * Cuenta los afiliados por estado.
     */
    public long contarPorEstado(String estado) {
        Query query = getSession().createQuery(
            "SELECT COUNT(a) FROM Afiliado a WHERE a.estado = :estado");
        query.setString("estado", estado);

        Long resultado = (Long) query.uniqueResult();
        return resultado != null ? resultado.longValue() : 0L;
    }

    /**
     * Obtiene todos los afiliados en alta con cuenta bancaria para el proceso de nomina.
     * Usada por el batch de nomina mensual.
     */
    public List obtenerAfiliadosConPensionActiva() {
        log.debug("Obteniendo afiliados con pension activa para nomina");

        return getSession().createQuery(
            "SELECT DISTINCT a FROM Afiliado a, Pension p " +
            "WHERE a.nss = p.nss " +
            "AND p.estado = 'APROBADA' " +
            "AND a.estado = 'ALTA' " +
            "AND a.iban IS NOT NULL " +
            "ORDER BY a.nss"
        ).list();
    }

    /**
     * Busca afiliados cuyo email no es nulo (para notificaciones masivas).
     */
    public List obtenerAfiliadosConEmail() {
        return getSession().createQuery(
            "FROM Afiliado a WHERE a.email IS NOT NULL AND a.estado = 'ALTA'"
        ).list();
    }

    /**
     * Guarda un nuevo afiliado.
     */
    public void guardar(Afiliado afiliado) {
        log.debug("Persistiendo nuevo afiliado: " + afiliado.getNss());
        getSession().save(afiliado);
    }

    /**
     * Actualiza un afiliado existente.
     */
    public void actualizar(Afiliado afiliado) {
        log.debug("Actualizando afiliado: " + afiliado.getNss());
        getSession().update(afiliado);
    }
}
