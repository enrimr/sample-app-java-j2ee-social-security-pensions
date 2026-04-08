package com.segsocial.giss.seguridad.ejb;

import javax.ejb.EJBLocalHome;
import javax.ejb.CreateException;

/**
 * Interfaz LocalHome del EJB de seguridad y autenticación.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface SeguridadLocalHome extends EJBLocalHome {

    SeguridadLocal create() throws CreateException;
}
