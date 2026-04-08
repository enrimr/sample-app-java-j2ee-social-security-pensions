package com.segsocial.giss.seguridad.ejb;

import javax.ejb.EJBLocalObject;
import com.segsocial.giss.seguridad.model.Usuario;
import com.segsocial.giss.common.exception.SeguridadException;

/**
 * Interfaz local del EJB de seguridad y autenticación.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface SeguridadLocal extends EJBLocalObject {

    Usuario autenticar(String login, String password) throws SeguridadException;

    void cerrarSesion(String login);

    boolean tienePermiso(String login, String recurso);

    void cambiarPassword(String login, String passwordActual, String passwordNuevo)
            throws SeguridadException;

    void desbloquearCuenta(String login, String usuarioAdmin);

    Usuario buscarUsuario(String login);
}
