package com.segsocial.giss.notificaciones.ejb;

import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import javax.ejb.CreateException;
import com.segsocial.giss.notificaciones.dao.NotificacionDAO;
import com.segsocial.giss.notificaciones.model.Notificacion;
import com.segsocial.giss.notificaciones.service.EmailService;
import com.segsocial.giss.afiliados.dao.AfiliadoDAO;
import com.segsocial.giss.afiliados.model.Afiliado;
import org.apache.log4j.Logger;
import java.util.Date;
import java.util.List;
import java.util.Calendar;

/**
 * EJB Stateless Session Bean para la gestión de notificaciones.
 * Coordina el envío de notificaciones por email a los afiliados.
 *
 * JNDI: giss/NotificacionBean/local
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class NotificacionBean implements SessionBean {

    private static final Logger log = Logger.getLogger(NotificacionBean.class);

    /** Horas de espera entre reintentos de envío */
    private static final int HORAS_ENTRE_REINTENTOS = 24;

    /** Máximo de intentos de envío */
    private static final int MAX_INTENTOS = 3;

    private SessionContext ctx;
    private NotificacionDAO notificacionDAO;
    private AfiliadoDAO afiliadoDAO;

    // -------------------------------------------------------------------------
    // Lifecycle EJB 2.x
    // -------------------------------------------------------------------------

    public void ejbCreate() throws CreateException {
        notificacionDAO = new NotificacionDAO();
        afiliadoDAO = new AfiliadoDAO();
        log.debug("NotificacionBean creado");
    }

    public void ejbRemove() {}
    public void ejbActivate() {}
    public void ejbPassivate() {}

    public void setSessionContext(SessionContext ctx) {
        this.ctx = ctx;
    }

    // -------------------------------------------------------------------------
    // Métodos de negocio
    // -------------------------------------------------------------------------

    /**
     * Envía una notificación de forma inmediata a un afiliado.
     *
     * @param nss             NSS del afiliado destinatario
     * @param tipoNotificacion Tipo de notificación (constantes en Notificacion)
     * @param asunto          Asunto del mensaje
     * @param cuerpo          Cuerpo HTML del mensaje
     */
    public void enviarNotificacion(String nss, String tipoNotificacion,
                                   String asunto, String cuerpo) {
        log.info("Enviando notificacion tipo=" + tipoNotificacion + " NSS=" + nss);

        Afiliado afiliado = afiliadoDAO.findByNss(nss);
        if (afiliado == null || afiliado.getEmail() == null || afiliado.getEmail().trim().length() == 0) {
            log.warn("Afiliado NSS=" + nss + " sin email registrado, notificacion omitida");
            return;
        }

        Notificacion notif = new Notificacion();
        notif.setNss(nss);
        notif.setEmailDestinatario(afiliado.getEmail());
        notif.setTipoNotificacion(tipoNotificacion);
        notif.setAsunto(asunto);
        notif.setCuerpoHtml(cuerpo);
        notif.setFechaCreacion(new Date());
        notif.setEstadoEnvio(Notificacion.ESTADO_PENDIENTE);
        notif.setIntentos(0);
        notif.setProximoIntento(new Date());

        try {
            EmailService emailService = new EmailService();
            emailService.enviar(afiliado.getEmail(), asunto, cuerpo);
            notif.setEstadoEnvio(Notificacion.ESTADO_ENVIADA);
            notif.setFechaEnvio(new Date());
            log.info("Notificacion enviada a " + afiliado.getEmail());
        } catch (Exception e) {
            log.error("Error al enviar notificacion NSS=" + nss + ": " + e.getMessage(), e);
            notif.setEstadoEnvio(Notificacion.ESTADO_FALLIDA);
            notif.setUltimoError(e.getMessage());
            calcularProximoIntento(notif);
        }

        notif.setIntentos(1);
        notificacionDAO.save(notif);
    }

    /**
     * Programa una notificación para envío posterior (asíncrono).
     *
     * @param notificacion Notificación a programar
     */
    public void programarNotificacion(Notificacion notificacion) {
        log.debug("Programando notificacion tipo=" + notificacion.getTipoNotificacion()
                + " NSS=" + notificacion.getNss());
        if (notificacion.getProximoIntento() == null) {
            notificacion.setProximoIntento(new Date());
        }
        notificacion.setEstadoEnvio(Notificacion.ESTADO_PENDIENTE);
        notificacion.setIntentos(0);
        notificacion.setFechaCreacion(new Date());
        notificacionDAO.save(notificacion);
    }

    /**
     * Reintenta el envío de todas las notificaciones pendientes.
     * Llamado periódicamente por NotificacionMasivaJob.
     */
    public void reintentarPendientes() {
        log.info("Iniciando reintento de notificaciones pendientes");
        List pendientes = notificacionDAO.findPendientes();
        log.info("Notificaciones pendientes: " + pendientes.size());

        int enviadas = 0;
        int fallidas = 0;

        for (int i = 0; i < pendientes.size(); i++) {
            Notificacion notif = (Notificacion) pendientes.get(i);

            if (notif.getIntentos() >= MAX_INTENTOS) {
                notif.setEstadoEnvio(Notificacion.ESTADO_FALLIDA);
                notificacionDAO.update(notif);
                fallidas++;
                continue;
            }

            try {
                EmailService emailService = new EmailService();
                emailService.enviar(notif.getEmailDestinatario(),
                        notif.getAsunto(), notif.getCuerpoHtml());
                notif.setEstadoEnvio(Notificacion.ESTADO_ENVIADA);
                notif.setFechaEnvio(new Date());
                enviadas++;
            } catch (Exception e) {
                log.warn("Reintento fallido para notificacion id=" + notif.getId()
                        + ": " + e.getMessage());
                notif.setUltimoError(e.getMessage());
                calcularProximoIntento(notif);
                fallidas++;
            }

            notif.setIntentos(notif.getIntentos() + 1);
            notificacionDAO.update(notif);
        }

        log.info("Reintentos completados: enviadas=" + enviadas + " fallidas=" + fallidas);
    }

    /**
     * Obtiene las notificaciones pendientes de envío.
     *
     * @return Lista de notificaciones pendientes
     */
    public List obtenerPendientes() {
        return notificacionDAO.findPendientes();
    }

    /**
     * Obtiene el historial de notificaciones de un afiliado.
     *
     * @param nss NSS del afiliado
     * @return Lista de notificaciones
     */
    public List obtenerPorAfiliado(String nss) {
        return notificacionDAO.findByNss(nss);
    }

    /**
     * Marca una notificación como enviada exitosamente.
     *
     * @param notificacionId ID de la notificación
     */
    public void marcarEnviada(Long notificacionId) {
        Notificacion notif = notificacionDAO.findById(notificacionId);
        if (notif != null) {
            notif.setEstadoEnvio(Notificacion.ESTADO_ENVIADA);
            notif.setFechaEnvio(new Date());
            notificacionDAO.update(notif);
        }
    }

    /**
     * Marca una notificación como fallida.
     *
     * @param notificacionId ID de la notificación
     * @param error          Descripción del error
     */
    public void marcarFallida(Long notificacionId, String error) {
        Notificacion notif = notificacionDAO.findById(notificacionId);
        if (notif != null) {
            notif.setEstadoEnvio(Notificacion.ESTADO_FALLIDA);
            notif.setUltimoError(error);
            notificacionDAO.update(notif);
        }
    }

    // -------------------------------------------------------------------------
    // Métodos privados
    // -------------------------------------------------------------------------

    private void calcularProximoIntento(Notificacion notif) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR_OF_DAY, HORAS_ENTRE_REINTENTOS);
        notif.setProximoIntento(cal.getTime());
    }
}
