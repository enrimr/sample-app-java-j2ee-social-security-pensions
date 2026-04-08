package com.segsocial.giss.cotizaciones.ejb;

import javax.ejb.EJBLocalHome;
import javax.ejb.CreateException;

/**
 * Interfaz LocalHome del EJB de gestión de cotizaciones.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface CotizacionLocalHome extends EJBLocalHome {

    CotizacionLocal create() throws CreateException;
}
