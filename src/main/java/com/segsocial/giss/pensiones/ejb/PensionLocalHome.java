package com.segsocial.giss.pensiones.ejb;

import javax.ejb.EJBLocalHome;
import javax.ejb.CreateException;

/**
 * Interfaz LocalHome del EJB de gestión de pensiones.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface PensionLocalHome extends EJBLocalHome {

    PensionLocal create() throws CreateException;
}
