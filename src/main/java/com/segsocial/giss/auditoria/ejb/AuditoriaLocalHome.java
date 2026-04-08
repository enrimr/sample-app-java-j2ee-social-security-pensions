package com.segsocial.giss.auditoria.ejb;

import javax.ejb.EJBLocalHome;
import javax.ejb.CreateException;

/**
 * Interfaz LocalHome del EJB de auditoría.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface AuditoriaLocalHome extends EJBLocalHome {

    AuditoriaLocal create() throws CreateException;
}
