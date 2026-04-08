package com.segsocial.giss.jms;

import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.ServiceLocator;
import com.segsocial.giss.pagos.ejb.PagoLocal;
import com.segsocial.giss.pagos.ejb.PagoLocalHome;
import org.apache.log4j.Logger;
import javax.ejb.EJBException;
import javax.ejb.MessageDrivenBean;
import javax.ejb.MessageDrivenContext;
import javax.jms.MapMessage;
import javax.jms.Message;
import javax.jms.MessageListener;

/**
 * Message-Driven Bean (MDB) para el procesamiento asíncrono de pagos.
 *
 * Recibe mensajes de la cola JMS queue/GissPagos y delega el
 * procesamiento al EJB PagoBean.
 *
 * Si el procesamiento falla, el contenedor JEE reintenta automáticamente
 * la entrega del mensaje (hasta el máximo configurado en jboss.xml).
 *
 * <b>Configuración en ejb-jar.xml:</b>
 * <pre>
 *   &lt;message-driven&gt;
 *     &lt;ejb-name&gt;PagoMessageBean&lt;/ejb-name&gt;
 *     &lt;ejb-class&gt;...PagoMessageBean&lt;/ejb-class&gt;
 *     &lt;transaction-type&gt;Container&lt;/transaction-type&gt;
 *   &lt;/message-driven&gt;
 * </pre>
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PagoMessageBean implements MessageDrivenBean, MessageListener {

    private static final Logger log = Logger.getLogger(PagoMessageBean.class);

    private MessageDrivenContext ctx;

    // -------------------------------------------------------------------------
    // Lifecycle MDB
    // -------------------------------------------------------------------------

    public void ejbCreate() {
        log.debug("PagoMessageBean instanciado");
    }

    public void ejbRemove() throws EJBException {
        log.debug("PagoMessageBean destruido");
    }

    public void setMessageDrivenContext(MessageDrivenContext ctx) throws EJBException {
        this.ctx = ctx;
    }

    // -------------------------------------------------------------------------
    // Procesamiento de mensajes
    // -------------------------------------------------------------------------

    /**
     * Procesa un mensaje de solicitud de pago recibido de la cola JMS.
     *
     * @param message Mensaje JMS recibido
     */
    public void onMessage(Message message) {
        if (!(message instanceof MapMessage)) {
            log.warn("PagoMessageBean recibio mensaje de tipo inesperado: "
                    + message.getClass().getName());
            return;
        }

        MapMessage mapMsg = (MapMessage) message;

        try {
            Long pensionId   = new Long(mapMsg.getLong("pensionId"));
            String nss       = mapMsg.getString("nss");
            String periodoNomina = mapMsg.getString("periodoNomina");

            log.info("Procesando pago asíncrono: pensionId=" + pensionId
                    + " NSS=" + nss + " periodo=" + periodoNomina);

            // Obtener el EJB de pagos via ServiceLocator
            PagoLocalHome pagoHome = (PagoLocalHome) ServiceLocator.getInstance()
                    .getLocalHome(Constants.JNDI_PAGO_LOCAL_HOME);
            PagoLocal pagoEjb = pagoHome.create();

            pagoEjb.procesarPago(pensionId, periodoNomina, "SISTEMA_MDB");

            log.info("Pago procesado exitosamente via MDB: pensionId=" + pensionId);

        } catch (Exception e) {
            log.error("Error al procesar mensaje de pago MDB: " + e.getMessage(), e);
            // Marcar la transacción para rollback: el mensaje se reencola
            ctx.setRollbackOnly();
        }
    }
}
