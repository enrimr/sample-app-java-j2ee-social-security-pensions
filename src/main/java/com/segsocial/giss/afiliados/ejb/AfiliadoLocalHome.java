package com.segsocial.giss.afiliados.ejb;

import javax.ejb.CreateException;
import javax.ejb.EJBLocalHome;

/**
 * Local Home interface del EJB de Afiliados.
 * Se usa para crear instancias del bean desde el mismo contenedor.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface AfiliadoLocalHome extends EJBLocalHome {

    /**
     * Crea una instancia del session bean de Afiliados.
     *
     * @return referencia local al bean
     * @throws CreateException si no se puede crear la instancia
     */
    AfiliadoLocal create() throws CreateException;
}
