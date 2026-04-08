package com.segsocial.giss.auditoria.ejb;

import javax.ejb.EJBLocalObject;
import com.segsocial.giss.auditoria.model.AuditoriaRegistro;
import java.util.List;
import java.util.Date;

/**
 * Interfaz local del EJB de auditoría.
 * Usa REQUIRES_NEW para que los registros de auditoría
 * sobrevivan al rollback de la transacción principal.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface AuditoriaLocal extends EJBLocalObject {

    void registrar(String login, String accion, String nssAfectado,
                   String descripcion, String ipOrigen);

    void registrarAcceso(String login, boolean exitoso, String ipOrigen);

    void registrarOperacion(String login, String accion, String nssAfectado,
                            String descripcion, String ipOrigen, String datosAnteriores);

    List consultarPorFechas(Date fechaDesde, Date fechaHasta);

    List consultarPorLogin(String login);

    List consultarPorNss(String nss);

    List consultarPorAccion(String accion);
}
