package com.segsocial.giss.common.util;

import org.apache.log4j.Logger;

import javax.ejb.EJBLocalHome;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * ServiceLocator - patron J2EE para cachear lookups JNDI y evitar overhead de red.
 * Implementa el patron Singleton y cachea las referencias a los Home interfaces
 * de los EJBs, DataSources y demas recursos JNDI.
 *
 * Este patron era muy comun en aplicaciones J2EE de 2008 para mejorar el rendimiento
 * evitando multiples llamadas JNDI que son costosas.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 * @see <a href="http://java.sun.com/blueprints/patterns/ServiceLocator.html">J2EE Service Locator Pattern</a>
 */
public class ServiceLocator {

    private static final Logger log = Logger.getLogger(ServiceLocator.class);

    private static ServiceLocator instance = null;

    private Context contextoInicial;
    private Map cache;

    private ServiceLocator() throws ServiceLocatorException {
        try {
            this.contextoInicial = new InitialContext();
            this.cache = new HashMap();
            log.info("ServiceLocator inicializado correctamente");
        } catch (NamingException e) {
            log.error("Error al inicializar ServiceLocator: " + e.getMessage(), e);
            throw new ServiceLocatorException("No se pudo inicializar el contexto JNDI", e);
        }
    }

    /**
     * Obtiene la instancia unica del ServiceLocator.
     * Thread-safe mediante sincronizacion (doble comprobacion).
     */
    public static ServiceLocator getInstance() throws ServiceLocatorException {
        if (instance == null) {
            synchronized (ServiceLocator.class) {
                if (instance == null) {
                    instance = new ServiceLocator();
                }
            }
        }
        return instance;
    }

    /**
     * Obtiene un Local Home de EJB desde cache o JNDI.
     *
     * @param jndiNombre nombre JNDI del EJB Local Home
     * @return EJBLocalHome cacheado
     * @throws ServiceLocatorException si el lookup falla
     */
    public EJBLocalHome getLocalHome(String jndiNombre) throws ServiceLocatorException {
        EJBLocalHome localHome = null;

        if (cache.containsKey(jndiNombre)) {
            localHome = (EJBLocalHome) cache.get(jndiNombre);
            log.debug("EJBLocalHome obtenido de cache: " + jndiNombre);
        } else {
            try {
                localHome = (EJBLocalHome) contextoInicial.lookup(jndiNombre);
                cache.put(jndiNombre, localHome);
                log.debug("EJBLocalHome registrado en cache: " + jndiNombre);
            } catch (NamingException e) {
                log.error("Error en lookup JNDI para: " + jndiNombre, e);
                throw new ServiceLocatorException("Error al buscar EJB: " + jndiNombre, e);
            }
        }
        return localHome;
    }

    /**
     * Obtiene un DataSource desde cache o JNDI.
     *
     * @param jndiNombre nombre JNDI del DataSource
     * @return DataSource
     * @throws ServiceLocatorException si el lookup falla
     */
    public DataSource getDataSource(String jndiNombre) throws ServiceLocatorException {
        DataSource ds = null;

        if (cache.containsKey(jndiNombre)) {
            ds = (DataSource) cache.get(jndiNombre);
        } else {
            try {
                ds = (DataSource) contextoInicial.lookup(jndiNombre);
                cache.put(jndiNombre, ds);
                log.info("DataSource registrado en cache: " + jndiNombre);
            } catch (NamingException e) {
                log.error("Error al obtener DataSource: " + jndiNombre, e);
                throw new ServiceLocatorException("Error al obtener DataSource: " + jndiNombre, e);
            }
        }
        return ds;
    }

    /**
     * Obtiene cualquier objeto JNDI por nombre.
     */
    public Object lookup(String jndiNombre) throws ServiceLocatorException {
        if (cache.containsKey(jndiNombre)) {
            return cache.get(jndiNombre);
        }
        try {
            Object obj = contextoInicial.lookup(jndiNombre);
            cache.put(jndiNombre, obj);
            return obj;
        } catch (NamingException e) {
            throw new ServiceLocatorException("Error en lookup JNDI: " + jndiNombre, e);
        }
    }

    /**
     * Limpia la cache de lookups JNDI. Util para tests y redeployments.
     */
    public void limpiarCache() {
        cache.clear();
        log.info("Cache de ServiceLocator limpiada");
    }

    /**
     * Excepcion interna del ServiceLocator.
     */
    public static class ServiceLocatorException extends Exception {

        private static final long serialVersionUID = 1L;

        public ServiceLocatorException(String mensaje) {
            super(mensaje);
        }

        public ServiceLocatorException(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    }
}
