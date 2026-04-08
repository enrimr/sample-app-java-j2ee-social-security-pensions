package com.segsocial.giss.batch.jobs;

import com.segsocial.giss.notificaciones.dao.NotificacionDAO;
import com.segsocial.giss.notificaciones.model.Notificacion;
import com.segsocial.giss.notificaciones.service.EmailService;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Job Quartz para el envio masivo de notificaciones pendientes por email.
 *
 * Se ejecuta diariamente a las 02:00h. Procesa las notificaciones en estado
 * PENDIENTE y las envia por email. Si el envio falla, reintenta hasta 3 veces
 * con un intervalo de 24h entre intentos.
 *
 * Configuracion Quartz: 0 0 2 * * ? (todos los dias a las 02:00h)
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class NotificacionMasivaJob implements Job {

    private static final Logger log = Logger.getLogger(NotificacionMasivaJob.class);

    private static final int MAX_INTENTOS   = 3;
    private static final int BATCH_SIZE     = 50; // Enviar de 50 en 50 para no sobrecargar SMTP

    public void execute(JobExecutionContext context) throws JobExecutionException {
        Date inicio = new Date();
        log.info("INICIO JOB NOTIFICACION MASIVA - " + inicio);

        NotificacionDAO notificacionDAO = new NotificacionDAO();
        EmailService    emailService    = new EmailService();

        int enviadas  = 0;
        int fallidas  = 0;
        int omitidas  = 0;

        // Obtener notificaciones pendientes
        List pendientes = notificacionDAO.findPendientes();
        log.info("Notificaciones pendientes: " + pendientes.size());

        for (int i = 0; i < pendientes.size(); i++) {
            Notificacion notif = (Notificacion) pendientes.get(i);

            // Verificar si debe intentarse (proximo intento)
            if (notif.getProximoIntento() != null && notif.getProximoIntento().after(new Date())) {
                omitidas++;
                continue;
            }

            try {
                emailService.enviar(notif);

                notif.setEstadoEnvio("ENVIADA");
                notif.setFechaEnvio(new Date());
                notif.setIntentos(notif.getIntentos() + 1);
                notif.setErrorEnvio(null);
                notificacionDAO.actualizar(notif);

                enviadas++;

                // Pausa entre envios para no saturar el servidor SMTP
                if (enviadas % BATCH_SIZE == 0) {
                    log.debug("Pausa entre batches de " + BATCH_SIZE + " emails...");
                    Thread.sleep(2000);
                }

            } catch (Exception e) {
                log.error("Error enviando notificacion ID: " + notif.getId() +
                          " - Destinatario: " + notif.getDestinatarioEmail() +
                          " - Error: " + e.getMessage());

                int intentosActuales = notif.getIntentos() + 1;
                notif.setIntentos(intentosActuales);
                notif.setErrorEnvio(e.getMessage());

                if (intentosActuales >= MAX_INTENTOS) {
                    notif.setEstadoEnvio("FALLIDA");
                    log.warn("Notificacion marcada como FALLIDA tras " + MAX_INTENTOS + " intentos. ID: " + notif.getId());
                } else {
                    // Programar proximo intento para 24h despues
                    Calendar cal = Calendar.getInstance();
                    cal.add(Calendar.HOUR, 24);
                    notif.setProximoIntento(cal.getTime());
                }

                notificacionDAO.actualizar(notif);
                fallidas++;
            }
        }

        long duracionMs = new Date().getTime() - inicio.getTime();
        log.info("FIN JOB NOTIFICACION MASIVA - Enviadas: " + enviadas +
                 " - Fallidas: " + fallidas + " - Omitidas: " + omitidas +
                 " - Duracion: " + duracionMs + "ms");
    }
}
