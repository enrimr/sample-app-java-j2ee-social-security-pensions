package com.segsocial.giss.jms;

import com.segsocial.giss.common.util.Constants;
import org.apache.log4j.Logger;
import javax.jms.Queue;
import javax.jms.QueueConnection;
import javax.jms.QueueConnectionFactory;
import javax.jms.QueueSender;
import javax.jms.QueueSession;
import javax.jms.MapMessage;
import javax.naming.InitialContext;

/**
 * Productor JMS para el envío asíncrono de notificaciones.
 * Publica mensajes en la cola JMS para que sean procesados
 * por el MDB NotificacionMessageBean.
 *
 * Cola JNDI: queue/GissNotificaciones
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class NotificacionProducer {

    private static final Logger log = Logger.getLogger(NotificacionProducer.class);

    /** JNDI de la fábrica de conexiones JMS */
    private static final String JNDI_FACTORY = "jms/GissConnectionFactory";

    /** JNDI de la cola de notificaciones */
    private static final String JNDI_QUEUE   = "queue/GissNotificaciones";

    /**
     * Envía una solicitud de notificación a la cola JMS.
     *
     * @param nss              NSS del afiliado destinatario
     * @param tipoNotificacion Tipo de notificación a enviar
     * @param asunto           Asunto del mensaje de email
     * @param cuerpoHtml       Cuerpo HTML del email
     */
    public void enviarNotificacion(String nss, String tipoNotificacion,
                                   String asunto, String cuerpoHtml) {
        QueueConnection conn = null;
        QueueSession session = null;
        QueueSender sender = null;

        try {
            InitialContext ctx = new InitialContext();
            QueueConnectionFactory factory =
                    (QueueConnectionFactory) ctx.lookup(JNDI_FACTORY);
            Queue queue = (Queue) ctx.lookup(JNDI_QUEUE);

            conn = factory.createQueueConnection();
            session = conn.createQueueSession(false, QueueSession.AUTO_ACKNOWLEDGE);
            sender = session.createSender(queue);

            MapMessage msg = session.createMapMessage();
            msg.setString("nss", nss);
            msg.setString("tipoNotificacion", tipoNotificacion);
            msg.setString("asunto", asunto);
            msg.setString("cuerpoHtml", cuerpoHtml);
            msg.setLong("timestamp", System.currentTimeMillis());

            sender.send(msg);
            log.info("Mensaje de notificacion enviado a cola JMS para NSS=" + nss
                    + " tipo=" + tipoNotificacion);

        } catch (Exception e) {
            log.error("Error al enviar mensaje JMS de notificacion NSS=" + nss
                    + ": " + e.getMessage(), e);
            // No propagar: la notificación puede reintentarse por batch
        } finally {
            cerrarRecursos(sender, session, conn);
        }
    }

    private void cerrarRecursos(QueueSender sender, QueueSession session,
                                 QueueConnection conn) {
        if (sender != null) {
            try { sender.close(); } catch (Exception e) { /* ignorar */ }
        }
        if (session != null) {
            try { session.close(); } catch (Exception e) { /* ignorar */ }
        }
        if (conn != null) {
            try { conn.close(); } catch (Exception e) { /* ignorar */ }
        }
    }
}
