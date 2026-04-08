package com.segsocial.giss.notificaciones.ejb;

import javax.ejb.EJBLocalHome;
import javax.ejb.CreateException;

/**
 * Interfaz LocalHome del EJB de gestión de notificaciones.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface NotificacionLocalHome extends EJBLocalHome {

    NotificacionLocal create() throws CreateException;
}
