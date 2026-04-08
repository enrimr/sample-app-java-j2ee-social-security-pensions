package com.segsocial.giss.batch.scheduler;

import com.segsocial.giss.batch.jobs.ConciliacionBancariaJob;
import com.segsocial.giss.batch.jobs.NominaJob;
import com.segsocial.giss.batch.jobs.NotificacionMasivaJob;
import com.segsocial.giss.batch.jobs.RevalorizacionJob;
import com.segsocial.giss.common.util.Constants;
import org.apache.log4j.Logger;
import org.quartz.CronTrigger;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.impl.StdSchedulerFactory;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.text.ParseException;

/**
 * Gestor del scheduler Quartz para los procesos batch de GISS.
 *
 * Se inicializa como ServletContextListener en web.xml, arrancando
 * el scheduler al desplegar la aplicacion y deteniendolo al desinstalarla.
 *
 * Jobs configurados:
 * - NominaJob:            Dia 28 de cada mes a las 06:00h
 * - RevalorizacionJob:    1 de enero a las 00:00h
 * - NotificacionMasivaJob: Todos los dias a las 02:00h
 * - ConciliacionBancariaJob: Todos los dias a las 08:00h
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class QuartzSchedulerManager implements ServletContextListener {

    private static final Logger log = Logger.getLogger(QuartzSchedulerManager.class);

    private static Scheduler scheduler;

    private static final String GRUPO_GISS = "GRUPO_GISS";

    // Expresiones Cron para cada job
    private static final String CRON_NOMINA             = "0 0 6 28 * ?";       // Dia 28 a las 06:00
    private static final String CRON_REVALORIZACION     = "0 0 0 1 1 ?";        // 1 enero medianoche
    private static final String CRON_NOTIFICACIONES     = "0 0 2 * * ?";        // Diario 02:00
    private static final String CRON_CONCILIACION       = "0 0 8 * * ?";        // Diario 08:00

    // =========================================================================
    // SERVLET CONTEXT LISTENER
    // =========================================================================

    public void contextInitialized(ServletContextEvent event) {
        log.info("Inicializando Quartz Scheduler para GISS...");
        try {
            inicializarScheduler();
            log.info("Quartz Scheduler iniciado correctamente. Jobs registrados: 4");
        } catch (Exception e) {
            log.error("Error critico al inicializar Quartz Scheduler", e);
            // No lanzamos excepcion para no impedir el despliegue de la app
        }
    }

    public void contextDestroyed(ServletContextEvent event) {
        log.info("Deteniendo Quartz Scheduler...");
        detenerScheduler();
    }

    // =========================================================================
    // INICIALIZACION
    // =========================================================================

    private synchronized void inicializarScheduler() throws SchedulerException, ParseException {
        if (scheduler != null && scheduler.isStarted()) {
            log.warn("El scheduler ya estaba iniciado");
            return;
        }

        // Crear scheduler desde quartz.properties
        StdSchedulerFactory factory = new StdSchedulerFactory();
        scheduler = factory.getScheduler();

        // Registrar todos los jobs
        registrarJob(Constants.JOB_NOMINA,
                     NominaJob.class,
                     CRON_NOMINA,
                     "Nomina mensual de pensiones - dia 28 a las 06:00h");

        registrarJob(Constants.JOB_REVALORIZACION,
                     RevalorizacionJob.class,
                     CRON_REVALORIZACION,
                     "Revalorizacion anual de pensiones - 1 enero");

        registrarJob(Constants.JOB_NOTIFICACION_MASIVA,
                     NotificacionMasivaJob.class,
                     CRON_NOTIFICACIONES,
                     "Envio masivo de notificaciones pendientes - diario 02:00h");

        registrarJob(Constants.JOB_CONCILIACION,
                     ConciliacionBancariaJob.class,
                     CRON_CONCILIACION,
                     "Conciliacion bancaria de pagos - diario 08:00h");

        scheduler.start();
        log.info("Scheduler Quartz arrancado. Proximas ejecuciones:");
        logProximasEjecuciones();
    }

    /**
     * Registra un Job y su CronTrigger en el scheduler.
     */
    private void registrarJob(String nombreJob, Class jobClass, String expresionCron, String descripcion)
            throws SchedulerException, ParseException {

        JobDetail jobDetail = new JobDetail(nombreJob, GRUPO_GISS, jobClass);
        jobDetail.setDescription(descripcion);
        jobDetail.setDurability(true); // Mantener job aunque no tenga trigger

        CronTrigger trigger = new CronTrigger(
            nombreJob + "_TRIGGER",
            GRUPO_GISS,
            nombreJob,
            GRUPO_GISS,
            expresionCron
        );

        scheduler.scheduleJob(jobDetail, trigger);
        log.info("Job registrado: " + nombreJob + " - Cron: " + expresionCron);
    }

    // =========================================================================
    // CONTROL DE JOBS EN TIEMPO DE EJECUCION
    // =========================================================================

    /**
     * Ejecuta un job inmediatamente (para pruebas manuales desde la consola batch).
     *
     * @param nombreJob nombre del job a ejecutar
     * @throws SchedulerException si hay error
     */
    public static void ejecutarAhora(String nombreJob) throws SchedulerException {
        if (scheduler == null || !scheduler.isStarted()) {
            throw new SchedulerException("El scheduler no esta iniciado");
        }
        log.info("Disparando ejecucion inmediata del job: " + nombreJob);
        scheduler.triggerJob(nombreJob, GRUPO_GISS);
    }

    /**
     * Pausa un job (no se ejecutara hasta que se reanude).
     */
    public static void pausarJob(String nombreJob) throws SchedulerException {
        if (scheduler != null) {
            scheduler.pauseJob(nombreJob, GRUPO_GISS);
            log.info("Job pausado: " + nombreJob);
        }
    }

    /**
     * Reanuda un job pausado.
     */
    public static void reanudarJob(String nombreJob) throws SchedulerException {
        if (scheduler != null) {
            scheduler.resumeJob(nombreJob, GRUPO_GISS);
            log.info("Job reanudado: " + nombreJob);
        }
    }

    /**
     * Obtiene el estado de un job (NORMAL, PAUSED, BLOCKED, ERROR).
     */
    public static String obtenerEstadoJob(String nombreJob) {
        if (scheduler == null) return "SCHEDULER_DOWN";
        try {
            Scheduler.TriggerState state = scheduler.getTriggerState(nombreJob + "_TRIGGER", GRUPO_GISS);
            return state.toString();
        } catch (SchedulerException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    /**
     * Obtiene el scheduler para consultas externas.
     */
    public static Scheduler getScheduler() {
        return scheduler;
    }

    private void detenerScheduler() {
        if (scheduler != null) {
            try {
                scheduler.shutdown(true); // Esperar que terminen los jobs en ejecucion
                log.info("Scheduler Quartz detenido correctamente");
            } catch (SchedulerException e) {
                log.error("Error al detener el Scheduler Quartz", e);
            }
        }
    }

    private void logProximasEjecuciones() {
        String[] jobs = {Constants.JOB_NOMINA, Constants.JOB_REVALORIZACION,
                         Constants.JOB_NOTIFICACION_MASIVA, Constants.JOB_CONCILIACION};
        for (int i = 0; i < jobs.length; i++) {
            try {
                org.quartz.Trigger trigger = scheduler.getTrigger(jobs[i] + "_TRIGGER", GRUPO_GISS);
                if (trigger != null) {
                    log.info("  " + jobs[i] + " -> Proxima ejecucion: " + trigger.getNextFireTime());
                }
            } catch (SchedulerException e) {
                log.warn("No se pudo obtener proxima ejecucion para: " + jobs[i]);
            }
        }
    }
}
