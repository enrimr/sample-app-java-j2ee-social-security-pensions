package com.segsocial.giss.empleadores.ejb;

import javax.ejb.EJBLocalHome;
import javax.ejb.CreateException;

/**
 * Interfaz LocalHome del EJB de gestión de empleadores.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface EmpleadorLocalHome extends EJBLocalHome {

    EmpleadorLocal create() throws CreateException;
}
