package com.segsocial.giss.pagos.ejb;

import javax.ejb.EJBLocalHome;
import javax.ejb.CreateException;

/**
 * Interfaz LocalHome del EJB de gestión de pagos.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface PagoLocalHome extends EJBLocalHome {

    PagoLocal create() throws CreateException;
}
