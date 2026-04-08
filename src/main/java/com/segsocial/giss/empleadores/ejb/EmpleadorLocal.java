package com.segsocial.giss.empleadores.ejb;

import javax.ejb.EJBLocalObject;
import com.segsocial.giss.empleadores.model.Empleador;
import java.util.List;

/**
 * Interfaz local del EJB de gestión de empleadores.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface EmpleadorLocal extends EJBLocalObject {

    void altaEmpleador(Empleador empleador);

    void modificarEmpleador(Empleador empleador);

    void bajaEmpleador(String ccc, String motivo, String usuarioLogin);

    Empleador buscarPorCcc(String ccc);

    Empleador buscarPorNif(String nif);

    List buscarPorRazonSocial(String razonSocial);

    List obtenerTodos();
}
