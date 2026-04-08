package com.segsocial.giss.beneficiarios.ejb;

import javax.ejb.EJBLocalHome;
import javax.ejb.CreateException;

/**
 * Interfaz LocalHome del EJB de gestión de beneficiarios.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface BeneficiarioLocalHome extends EJBLocalHome {

    BeneficiarioLocal create() throws CreateException;
}
