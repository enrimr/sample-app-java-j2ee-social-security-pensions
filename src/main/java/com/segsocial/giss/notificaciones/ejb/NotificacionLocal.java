package com.segsocial.giss.notificaciones.ejb;

import javax.ejb.EJBLocalObject;
import com.segsocial.giss.notificaciones.model.Notificacion;
import java.util.List;

/**
 * Interfaz local del EJB de gestión de notificaciones.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface NotificacionLocal extends EJBLocalObject {

    void enviarNotificacion(String nss, String tipoNotificacion, String asunto, String cuerpo);

    void programarNotificacion(Notificacion notificacion);

    void reintentarPendientes();

    List obtenerPendientes();

    List obtenerPorAfiliado(String nss);

    void marcarEnviada(Long notificacionId);

    void marcarFallida(Long notificacionId, String error);
}
