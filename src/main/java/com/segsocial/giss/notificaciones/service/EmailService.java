package com.segsocial.giss.notificaciones.service;

import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.notificaciones.model.Notificacion;
import org.apache.log4j.Logger;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Date;
import java.util.Properties;

/**
 * Servicio de envio de emails para notificaciones a ciudadanos.
 *
 * Usa JavaMail 1.4 con una sesion SMTP configurada via JNDI en el servidor JBoss.
 * El servidor SMTP se configura en jboss-service.xml como un MBean de JavaMail.
 *
 * Caracteristicas:
 * - Envio de email en formato MIME multipart (HTML + texto alternativo)
 * - Remitente: notificaciones@seg-social.es
 * - Soporte para CC a la Unidad de Gestion correspondiente
 * - Cabeceras identificativas del sistema GISS
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class EmailService {

    private static final Logger log = Logger.getLogger(EmailService.class);

    private static final String REMITENTE       = "notificaciones@seg-social.es";
    private static final String NOMBRE_REMIT    = "Seguridad Social - Notificaciones GISS";
    private static final String CHARSET         = "ISO-8859-1";

    private Session mailSession;

    public EmailService() {
        inicializarSesionMail();
    }

    /**
     * Inicializa la sesion JavaMail desde JNDI o con configuracion por defecto.
     */
    private void inicializarSesionMail() {
        try {
            Context ctx = new InitialContext();
            mailSession = (Session) ctx.lookup(Constants.JNDI_MAIL_SESSION);
            log.info("Sesion JavaMail obtenida de JNDI: " + Constants.JNDI_MAIL_SESSION);
        } catch (NamingException e) {
            log.warn("No se pudo obtener sesion mail de JNDI. Usando configuracion por defecto.", e);
            // Fallback para entorno de desarrollo
            Properties props = new Properties();
            props.put("mail.smtp.host", "localhost");
            props.put("mail.smtp.port", "25");
            props.put("mail.transport.protocol", "smtp");
            mailSession = Session.getDefaultInstance(props);
            log.info("Sesion JavaMail configurada con SMTP localhost:25");
        }
    }

    /**
     * Envia una notificacion por email al ciudadano.
     *
     * @param notificacion datos de la notificacion (destinatario, asunto, cuerpo)
     * @throws MessagingException si hay error en el envio
     */
    public void enviar(Notificacion notificacion) throws MessagingException {
        if (notificacion == null) {
            throw new IllegalArgumentException("La notificacion no puede ser nula");
        }

        if (notificacion.getDestinatarioEmail() == null ||
            notificacion.getDestinatarioEmail().trim().length() == 0) {
            throw new MessagingException("El email del destinatario es obligatorio");
        }

        log.info("Enviando email - Tipo: " + notificacion.getTipoNotificacion() +
                 " - Destinatario: " + notificacion.getDestinatarioEmail() +
                 " - NSS: " + notificacion.getNss());

        MimeMessage mensaje = new MimeMessage(mailSession);

        // Configurar remitente
        mensaje.setFrom(new InternetAddress(REMITENTE, NOMBRE_REMIT, CHARSET));

        // Configurar destinatario
        String emailDest = notificacion.getDestinatarioEmail().trim();
        String nombreDest = notificacion.getDestinatarioNombre() != null ?
                           notificacion.getDestinatarioNombre() : emailDest;
        mensaje.setRecipient(Message.RecipientType.TO,
            new InternetAddress(emailDest, nombreDest, CHARSET));

        // Asunto
        mensaje.setSubject(notificacion.getAsunto(), CHARSET);

        // Fecha de envio
        mensaje.setSentDate(new Date());

        // Cabeceras personalizadas para identificacion y trazabilidad
        mensaje.setHeader("X-GISS-NSS",       notificacion.getNss() != null ? notificacion.getNss() : "");
        mensaje.setHeader("X-GISS-Tipo",      notificacion.getTipoNotificacion());
        mensaje.setHeader("X-GISS-ID",        notificacion.getId() != null ?
                                              notificacion.getId().toString() : "");
        mensaje.setHeader("X-Mailer",         "GISS Notificaciones v1.0");

        // Construir cuerpo MIME multipart (HTML + texto plano alternativo)
        MimeMultipart multipart = new MimeMultipart("alternative");

        // Parte de texto plano
        if (notificacion.getCuerpoTexto() != null && notificacion.getCuerpoTexto().trim().length() > 0) {
            MimeBodyPart parteTexto = new MimeBodyPart();
            parteTexto.setText(notificacion.getCuerpoTexto(), CHARSET);
            multipart.addBodyPart(parteTexto);
        }

        // Parte HTML
        String cuerpoHtml = notificacion.getCuerpoHtml();
        if (cuerpoHtml == null || cuerpoHtml.trim().length() == 0) {
            // Generar HTML basico si no hay contenido HTML
            cuerpoHtml = generarHtmlBasico(notificacion);
        }

        MimeBodyPart parteHtml = new MimeBodyPart();
        parteHtml.setContent(cuerpoHtml, "text/html; charset=" + CHARSET);
        multipart.addBodyPart(parteHtml);

        mensaje.setContent(multipart);

        // Enviar
        Transport.send(mensaje);

        log.info("Email enviado correctamente a: " + emailDest +
                 " - Asunto: " + notificacion.getAsunto());
    }

    /**
     * Genera una notificacion de alta de afiliado.
     */
    public Notificacion crearNotificacionAlta(String nss, String nombreCompleto, String emailDestino) {
        Notificacion notif = new Notificacion();
        notif.setNss(nss);
        notif.setTipoNotificacion(Notificacion.TIPO_ALTA_CONFIRMADA);
        notif.setDestinatarioEmail(emailDestino);
        notif.setDestinatarioNombre(nombreCompleto);
        notif.setAsunto("Confirmacion de Alta en la Seguridad Social - NSS: " + nss);

        String cuerpo = generarPlantillaAlta(nss, nombreCompleto);
        notif.setCuerpoHtml(cuerpo);
        notif.setCuerpoTexto(
            "Estimado/a " + nombreCompleto + ",\n\n" +
            "Le comunicamos que su alta en la Seguridad Social ha sido procesada correctamente.\n" +
            "Su Numero de Seguridad Social es: " + nss + "\n\n" +
            "Ministerio de Trabajo y Asuntos Sociales\n" +
            "Sistema GISS - Seguridad Social"
        );
        return notif;
    }

    /**
     * Genera una notificacion de resolucion de pension.
     */
    public Notificacion crearNotificacionResolucionPension(String nss, String nombreCompleto,
            String emailDestino, String tipoPension, String resolucion, java.math.BigDecimal importe) {

        Notificacion notif = new Notificacion();
        notif.setNss(nss);

        boolean aprobada = "APROBADA".equals(resolucion);
        notif.setTipoNotificacion(aprobada ? Notificacion.TIPO_PENSION_APROBADA : Notificacion.TIPO_PENSION_DENEGADA);
        notif.setDestinatarioEmail(emailDestino);
        notif.setDestinatarioNombre(nombreCompleto);

        String tipoDescriptivo = getTipoDescriptivo(tipoPension);
        notif.setAsunto("Resolucion solicitud pension de " + tipoDescriptivo +
                        " - NSS: " + nss +
                        " - " + (aprobada ? "APROBADA" : "DENEGADA"));

        notif.setCuerpoHtml(generarPlantillaResolucion(
            nss, nombreCompleto, tipoPension, resolucion, importe));
        return notif;
    }

    /**
     * Genera una notificacion de pago de nomina.
     */
    public Notificacion crearNotificacionPago(String nss, String nombreCompleto,
            String emailDestino, java.math.BigDecimal importeNeto, String periodo) {

        Notificacion notif = new Notificacion();
        notif.setNss(nss);
        notif.setTipoNotificacion(Notificacion.TIPO_PAGO_EMITIDO);
        notif.setDestinatarioEmail(emailDestino);
        notif.setDestinatarioNombre(nombreCompleto);
        notif.setAsunto("Abono de pension - Periodo " + periodo + " - Importe: " +
                        com.segsocial.giss.common.util.ImporteUtil.formatearEuros(importeNeto));

        notif.setCuerpoTexto(
            "Estimado/a " + nombreCompleto + ",\n\n" +
            "Le comunicamos que el abono correspondiente al periodo " + periodo +
            " por importe de " + com.segsocial.giss.common.util.ImporteUtil.formatearEuros(importeNeto) +
            " ha sido emitido y sera acreditado en su cuenta bancaria en los proximos dias habiles.\n\n" +
            "Atencion Ciudadana: 901 50 20 50\n" +
            "Ministerio de Trabajo y Asuntos Sociales"
        );
        return notif;
    }

    // =========================================================================
    // PLANTILLAS HTML
    // =========================================================================

    private String generarHtmlBasico(Notificacion notif) {
        StringBuffer html = new StringBuffer();
        html.append("<!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 4.01 Transitional//EN\">\n");
        html.append("<html><head><meta http-equiv=\"Content-Type\" content=\"text/html; charset=ISO-8859-1\"></head>\n");
        html.append("<body style=\"font-family: Arial, sans-serif; font-size: 12px;\">\n");
        html.append("<table width=\"600\" border=\"0\" cellpadding=\"10\">\n");
        html.append("<tr><td bgcolor=\"#003087\"><img src=\"cid:logo\" alt=\"Seg Social\" />");
        html.append("<span style=\"color:white;font-size:16px;\">Seguridad Social de Espa&ntilde;a</span></td></tr>\n");
        html.append("<tr><td><p>Estimado/a " + (notif.getDestinatarioNombre() != null ? notif.getDestinatarioNombre() : "ciudadano/a") + ",</p>\n");
        html.append("<p>" + (notif.getCuerpoTexto() != null ? notif.getCuerpoTexto().replaceAll("\n", "<br/>") : "") + "</p>\n");
        html.append("</td></tr>\n");
        html.append("<tr><td bgcolor=\"#eeeeee\"><small>Este mensaje ha sido generado automaticamente por el sistema GISS. ");
        html.append("Por favor, no responda a este email.</small></td></tr>\n");
        html.append("</table>\n</body></html>");
        return html.toString();
    }

    private String generarPlantillaAlta(String nss, String nombreCompleto) {
        StringBuffer html = new StringBuffer();
        html.append("<!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 4.01 Transitional//EN\">\n");
        html.append("<html><body style=\"font-family: Arial, sans-serif;\">\n");
        html.append("<h2 style=\"color:#003087;\">Confirmaci&oacute;n de Alta en la Seguridad Social</h2>\n");
        html.append("<p>Estimado/a <strong>" + nombreCompleto + "</strong>,</p>\n");
        html.append("<p>Nos complace comunicarle que su alta en el sistema de la Seguridad Social ");
        html.append("Espa&ntilde;ola ha sido tramitada y registrada correctamente.</p>\n");
        html.append("<table border=\"1\" cellpadding=\"5\" style=\"border-collapse:collapse;\">\n");
        html.append("<tr><td><strong>N&uacute;mero de Seguridad Social:</strong></td><td><strong>" + nss + "</strong></td></tr>\n");
        html.append("<tr><td><strong>Fecha de alta:</strong></td><td>" + new java.text.SimpleDateFormat("dd/MM/yyyy").format(new Date()) + "</td></tr>\n");
        html.append("</table>\n");
        html.append("<p>Conserve su NSS ya que lo necesitar&aacute; para cualquier tramite con la Seguridad Social.</p>\n");
        html.append("<p>Atentamente,<br/>Direcci&oacute;n General de la Tesoreria General de la Seguridad Social</p>\n");
        html.append("</body></html>");
        return html.toString();
    }

    private String generarPlantillaResolucion(String nss, String nombre,
            String tipo, String resolucion, java.math.BigDecimal importe) {
        boolean aprobada = "APROBADA".equals(resolucion);
        StringBuffer html = new StringBuffer();
        html.append("<html><body style=\"font-family: Arial, sans-serif;\">\n");
        html.append("<h2 style=\"color:" + (aprobada ? "#006600" : "#cc0000") + ";\">Resoluci&oacute;n de Solicitud de Pensi&oacute;n</h2>\n");
        html.append("<p>Estimado/a <strong>" + nombre + "</strong>,</p>\n");
        html.append("<p>Le comunicamos que su solicitud de pensi&oacute;n de <strong>" + getTipoDescriptivo(tipo) + "</strong> ");
        html.append("ha sido resuelta con el siguiente resultado:</p>\n");
        html.append("<h3 style=\"color:" + (aprobada ? "#006600" : "#cc0000") + ";\">" + resolucion + "</h3>\n");
        if (aprobada && importe != null) {
            html.append("<p>Importe mensual aprobado: <strong>" +
                com.segsocial.giss.common.util.ImporteUtil.formatearEuros(importe) + "</strong></p>\n");
        }
        html.append("<p>Para cualquier consulta, puede acudir a su Direcci&oacute;n Provincial de la Seguridad Social.");
        html.append("</p></body></html>");
        return html.toString();
    }

    private String getTipoDescriptivo(String tipo) {
        if ("JUBILACION".equals(tipo))  return "jubilaci\u00f3n";
        if ("INVALIDEZ".equals(tipo))   return "invalidez";
        if ("VIUDEDAD".equals(tipo))    return "viudedad";
        if ("ORFANDAD".equals(tipo))    return "orfandad";
        return tipo != null ? tipo.toLowerCase() : "";
    }
}
