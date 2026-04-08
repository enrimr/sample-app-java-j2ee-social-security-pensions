package com.segsocial.giss.batch.jobs;

import com.segsocial.giss.common.util.ImporteUtil;
import com.segsocial.giss.pensiones.dao.PensionDAO;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Job Quartz para la revalorizacion anual de pensiones.
 *
 * Se ejecuta el 1 de enero de cada anyo. Aplica el IPC (Indice de Precios
 * al Consumo) establecido por el Gobierno a todas las pensiones activas.
 *
 * El porcentaje de revalorizacion se obtiene de la tabla GISS_PARAMETROS_SISTEMA
 * con la clave 'IPC_REVALORIZACION_ANYO_XXXX'.
 *
 * LEGISLACION: Art. 48 LGSS - Las pensiones del sistema de la SS se revalorizaran
 * al comienzo de cada anyo en funcion del IPC.
 *
 * Configuracion Quartz: 0 0 0 1 1 ? (1 enero a medianoche)
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class RevalorizacionJob implements Job {

    private static final Logger log = Logger.getLogger(RevalorizacionJob.class);

    // IPC 2008 estimado: 4.1% (valor real historico)
    private static final BigDecimal IPC_DEFAULT_2008 = new BigDecimal("0.041");

    public void execute(JobExecutionContext context) throws JobExecutionException {
        Date inicio = new Date();
        log.info("==========================================================");
        log.info("INICIO JOB REVALORIZACION ANUAL - " + inicio);
        log.info("==========================================================");

        int anyoActual = obtenerAnyoActual();
        log.info("Aplicando revalorizacion para el anyo: " + anyoActual);

        PensionDAO pensionDAO = new PensionDAO();

        // Obtener el porcentaje de revalorizacion para este anyo
        BigDecimal porcentajeIpc = obtenerPorcentajeIpc(anyoActual);
        log.info("Porcentaje IPC para revalorizacion: " + (porcentajeIpc.multiply(new BigDecimal("100"))) + "%");

        // Obtener todas las pensiones aprobadas
        List pensionesActivas = pensionDAO.findPensionesAprobadas();
        log.info("Total pensiones a revalorizar: " + pensionesActivas.size());

        int pensionesRevalorizadas = 0;
        int errores = 0;

        for (int i = 0; i < pensionesActivas.size(); i++) {
            com.segsocial.giss.pensiones.model.Pension pension =
                (com.segsocial.giss.pensiones.model.Pension) pensionesActivas.get(i);

            try {
                BigDecimal importeAnterior = pension.getImporteMensual();
                BigDecimal importeNuevo    = ImporteUtil.aplicarIncremento(importeAnterior, porcentajeIpc.doubleValue());

                // Aplicar tope maximo de pension 2008
                BigDecimal topeMaximo = new BigDecimal("2272.76");
                if (importeNuevo.compareTo(topeMaximo) > 0) {
                    importeNuevo = topeMaximo;
                }

                pension.setImporteMensual(importeNuevo);
                pension.setFechaModificacion(new Date());
                pension.setUsuarioModificacion("BATCH_REVALORIZACION_" + anyoActual);

                pensionDAO.actualizar(pension);

                if (i % 100 == 0) { // Log progreso cada 100
                    log.debug("Procesadas " + i + " pensiones...");
                }

                pensionesRevalorizadas++;

            } catch (Exception e) {
                log.error("Error revalorizando pension ID: " + pension.getId() + " - " + e.getMessage());
                errores++;
            }
        }

        long duracionMs = new Date().getTime() - inicio.getTime();

        log.info("==========================================================");
        log.info("FIN JOB REVALORIZACION ANUAL");
        log.info("Anyo: " + anyoActual + " - IPC aplicado: " + porcentajeIpc);
        log.info("Pensiones revalorizadas: " + pensionesRevalorizadas);
        log.info("Errores: " + errores);
        log.info("Duracion: " + duracionMs + "ms");
        log.info("==========================================================");
    }

    private int obtenerAnyoActual() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        return cal.get(java.util.Calendar.YEAR);
    }

    /**
     * Obtiene el porcentaje de IPC de la tabla de parametros del sistema.
     * Si no existe, usa el valor por defecto.
     *
     * En produccion: SELECT VALOR FROM GISS_PARAMETROS WHERE CLAVE = 'IPC_' + anyo
     */
    private BigDecimal obtenerPorcentajeIpc(int anyo) {
        // MOCK: En produccion consultaria la BD
        log.info("Obteniendo IPC para anyo " + anyo + " (MOCK - usando valor " + IPC_DEFAULT_2008 + ")");
        return IPC_DEFAULT_2008;
    }
}
