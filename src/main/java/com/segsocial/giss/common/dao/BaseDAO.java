package com.segsocial.giss.common.dao;

import com.segsocial.giss.common.model.BaseEntity;
import org.apache.log4j.Logger;
import org.hibernate.Criteria;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.criterion.Projections;

import java.io.Serializable;
import java.util.List;

/**
 * DAO base con operaciones CRUD genericas usando Hibernate 3.
 * Todos los DAOs de la aplicacion GISS extienden esta clase.
 *
 * Gestion de sesion: se usa getCurrentSession() que enlaza con la
 * transaccion JTA del contenedor EJB.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public abstract class BaseDAO {

    private static final Logger log = Logger.getLogger(BaseDAO.class);

    private static SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new Configuration()
                    .configure("hibernate.cfg.xml")
                    .buildSessionFactory();
            log.info("Hibernate SessionFactory inicializada correctamente");
        } catch (HibernateException ex) {
            log.error("Error critico al inicializar Hibernate SessionFactory", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    /**
     * Obtiene la sesion Hibernate actual enlazada con la transaccion JTA.
     */
    protected Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    /**
     * Persiste una nueva entidad en base de datos.
     *
     * @param entidad la entidad a guardar
     * @return el identificador generado
     */
    public Serializable guardar(BaseEntity entidad) {
        log.debug("Guardando entidad: " + entidad.getClass().getSimpleName());
        return getSession().save(entidad);
    }

    /**
     * Actualiza una entidad existente en base de datos.
     *
     * @param entidad la entidad a actualizar
     */
    public void actualizar(BaseEntity entidad) {
        log.debug("Actualizando entidad: " + entidad.getClass().getSimpleName() + " id=" + entidad.getId());
        getSession().update(entidad);
    }

    /**
     * Guarda o actualiza segun si la entidad es nueva o existente.
     */
    public void guardarOActualizar(BaseEntity entidad) {
        getSession().saveOrUpdate(entidad);
    }

    /**
     * Elimina una entidad de base de datos.
     *
     * @param entidad la entidad a eliminar
     */
    public void eliminar(BaseEntity entidad) {
        log.debug("Eliminando entidad: " + entidad.getClass().getSimpleName() + " id=" + entidad.getId());
        getSession().delete(entidad);
    }

    /**
     * Busca una entidad por su identificador primario.
     *
     * @param clase     clase de la entidad
     * @param id        identificador primario
     * @return la entidad encontrada o null
     */
    public Object buscarPorId(Class clase, Serializable id) {
        log.debug("Buscando " + clase.getSimpleName() + " con id=" + id);
        return getSession().get(clase, id);
    }

    /**
     * Obtiene el total de registros de una entidad.
     *
     * @param clase clase de la entidad
     * @return numero total de registros
     */
    public long contarTodos(Class clase) {
        Criteria criteria = getSession().createCriteria(clase);
        criteria.setProjection(Projections.rowCount());
        return ((Long) criteria.uniqueResult()).longValue();
    }

    /**
     * Ejecuta una consulta HQL y devuelve la lista de resultados.
     *
     * @param hql       consulta HQL
     * @param params    parametros de la consulta (posicional, comenzando en 0)
     * @return lista de resultados
     */
    protected List ejecutarConsulta(String hql, Object[] params) {
        Query query = getSession().createQuery(hql);
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                query.setParameter(i, params[i]);
            }
        }
        return query.list();
    }

    /**
     * Ejecuta una consulta HQL con paginacion.
     */
    protected List ejecutarConsultaPaginada(String hql, Object[] params, int primerResultado, int maxResultados) {
        Query query = getSession().createQuery(hql);
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                query.setParameter(i, params[i]);
            }
        }
        query.setFirstResult(primerResultado);
        query.setMaxResults(maxResultados);
        return query.list();
    }

    /**
     * Ejecuta un UPDATE o DELETE HQL y devuelve el numero de registros afectados.
     */
    protected int ejecutarActualizacion(String hql, Object[] params) {
        Query query = getSession().createQuery(hql);
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                query.setParameter(i, params[i]);
            }
        }
        return query.executeUpdate();
    }

    /**
     * Vacia la cache de primer nivel de Hibernate.
     */
    protected void flush() {
        getSession().flush();
    }

    /**
     * Evita problemas de cache cargando la entidad fresca desde BD.
     */
    protected void evict(Object entidad) {
        getSession().evict(entidad);
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
