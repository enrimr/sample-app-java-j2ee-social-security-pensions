package com.segsocial.giss.jms;

import org.apache.log4j.Logger;
import javax.jms.Queue;
import javax.jms.QueueConnection;
import javax.jms.QueueConnectionFactory;
import javax.jms.QueueSender;
import javax.jms.QueueSession;
import javax.jms.MapMessage;
import javax.naming.InitialContext;
import java.math.BigDecimal;

/**
 * Productor JMS para el envío asíncrono de pagos de nómina.
 * Publica solicitudes de pago en la cola JMS para que sean
 * procesadas por PagoMessageBean (MDB).
 *
 * Cola JNDI: queue/GissPagos
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PagoProducer {

    private static final Logger log = Logger.getLogger(PagoProducer.class);

    /** JNDI de la fábrica de conexiones JMS */
    private static final String JNDI_FACTORY = "jms/GissConnectionFactory";

    /** JNDI de la cola de pagos */
    private static final String JNDI_QUEUE   = "queue/GissPagos";

    /**
     * Envía una solicitud de procesamiento de pago a la cola JMS.
     *
     * @param pensionId    ID de la pensión a pagar
     * @param nss          NSS del pensionista
     * @param iban         IBAN de destino del pago
     * @param importe      Importe bruto de la nómina
     * @param periodoNomina Periodo de la nómina (yyyy-MM)
     */
    public void enviarSolicitudPago(Long pensionId, String nss, String iban,
                                    BigDecimal importe, String periodoNomina) {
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
            msg.setLong("pensionId", pensionId.longValue());
            msg.setString("nss", nss);
            msg.setString("iban", iban);
            msg.setString("importe", importe.toPlainString());
            msg.setString("periodoNomina", periodoNomina);
            msg.setLong("timestamp", System.currentTimeMillis());

            sender.send(msg);
            log.info("Solicitud de pago enviada a cola JMS: pensionId=" + pensionId
                    + " NSS=" + nss + " periodo=" + periodoNomina
                    + " importe=" + importe);

        } catch (Exception e) {
            log.error("Error al enviar solicitud de pago JMS pensionId=" + pensionId
                    + ": " + e.getMessage(), e);
            throw new RuntimeException("Error JMS al encolar pago: " + e.getMessage(), e);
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
