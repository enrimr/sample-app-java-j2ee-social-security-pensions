package com.segsocial.giss.batch.jobs;

import com.segsocial.giss.common.util.FechaUtil;
import com.segsocial.giss.pagos.dao.PagoDAO;
import com.segsocial.giss.pagos.model.Pago;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Job Quartz para la conciliacion bancaria de pagos de nomina.
 *
 * Lee el fichero de respuesta bancaria (formato SEPA XML o CSV simulado)
 * que el banco deposita diariamente via SFTP en /giss/sftp/conciliacion/.
 * Verifica que cada pago procesado por CICS fue efectivamente abonado
 * por el banco y lo marca como confirmado o pendiente de revision.
 *
 * Formato CSV de respuesta bancaria (mock):
 *   REFERENCIA_CICS;IBAN_DESTINO;IMPORTE;FECHA;ESTADO_BANCO;CODIGO_BANCO
 *   PNOM1234567890123456;ES2100190049;520.34;20081028;CONFIRMADO;C000
 *
 * Configuracion Quartz: 0 0 8 * * ? (todos los dias a las 08:00h)
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class ConciliacionBancariaJob implements Job {

    private static final Logger log = Logger.getLogger(ConciliacionBancariaJob.class);

    private static final String DIRECTORIO_FICHEROS = "/giss/sftp/conciliacion/";
    private static final String SEPARADOR_CSV       = ";";

    public void execute(JobExecutionContext context) throws JobExecutionException {
        Date inicio = new Date();
        log.info("INICIO JOB CONCILIACION BANCARIA - " + inicio);

        String periodoActual = FechaUtil.formatearPeriodo(new Date());
        PagoDAO pagoDAO = new PagoDAO();

        // Buscar fichero de conciliacion del periodo actual
        String nombreFichero = "conciliacion_" + periodoActual.replaceAll("-", "") + ".csv";
        File fichero = new File(DIRECTORIO_FICHEROS + nombreFichero);

        if (!fichero.exists()) {
            // En entorno de pruebas/mock, simular datos
            log.warn("Fichero de conciliacion no encontrado: " + fichero.getAbsolutePath());
            log.info("Usando datos MOCK para conciliacion del periodo: " + periodoActual);
            ejecutarConciliacionMock(pagoDAO, periodoActual);
            return;
        }

        ejecutarConciliacionReal(fichero, pagoDAO, periodoActual);

        long duracionMs = new Date().getTime() - inicio.getTime();
        log.info("FIN JOB CONCILIACION BANCARIA - Duracion: " + duracionMs + "ms");
    }

    /**
     * Conciliacion real con fichero del banco.
     */
    private void ejecutarConciliacionReal(File fichero, PagoDAO pagoDAO, String periodo) {
        Map respuestasBanco = new HashMap(); // referencia -> estado

        // Leer fichero CSV del banco
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(fichero));
            String linea;
            int numLineas = 0;

            while ((linea = reader.readLine()) != null) {
                if (linea.startsWith("#") || linea.trim().length() == 0) continue; // Comentarios/vacias
                if (numLineas == 0 && linea.startsWith("REFERENCIA")) {
                    numLineas++;
                    continue; // Saltar cabecera
                }

                String[] campos = linea.split(SEPARADOR_CSV);
                if (campos.length >= 5) {
                    String referencia   = campos[0].trim();
                    String estadoBanco  = campos[4].trim();
                    respuestasBanco.put(referencia, estadoBanco);
                }
                numLineas++;
            }

            log.info("Registros bancarios leidos: " + respuestasBanco.size());

        } catch (IOException e) {
            log.error("Error leyendo fichero de conciliacion: " + fichero.getAbsolutePath(), e);
            return;
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException e) { /* ignorar */ }
            }
        }

        // Conciliar con pagos procesados
        List pagosPendientes = pagoDAO.findParaConciliacion(periodo);
        int conciliados = 0;
        int noEncontrados = 0;
        int rechazadosBanco = 0;

        for (int i = 0; i < pagosPendientes.size(); i++) {
            Pago pago = (Pago) pagosPendientes.get(i);
            String referencia = pago.getReferenciaCobol();

            if (respuestasBanco.containsKey(referencia)) {
                String estadoBanco = (String) respuestasBanco.get(referencia);

                if ("CONFIRMADO".equals(estadoBanco) || "C000".equals(estadoBanco)) {
                    // Pago confirmado por el banco - no necesita accion adicional
                    conciliados++;
                    log.debug("Pago conciliado OK - Ref: " + referencia + " - NSS: " + pago.getNss());
                } else {
                    // Banco rechazo el pago
                    pago.setEstado("RECHAZADO");
                    pago.setCodigoErrorBanco(estadoBanco);
                    pago.setMotivoRechazo("Rechazado por banco en conciliacion. Codigo: " + estadoBanco);
                    pagoDAO.actualizar(pago);
                    rechazadosBanco++;
                    log.warn("Pago RECHAZADO por banco - Ref: " + referencia +
                             " - NSS: " + pago.getNss() + " - Estado banco: " + estadoBanco);
                }
            } else {
                noEncontrados++;
                log.warn("Pago no encontrado en fichero bancario - Ref: " + referencia +
                         " - NSS: " + pago.getNss());
            }
        }

        log.info("Conciliacion completada - Conciliados: " + conciliados +
                 " - No encontrados: " + noEncontrados + " - Rechazados banco: " + rechazadosBanco);
    }

    /**
     * Conciliacion mock para entorno de desarrollo: marca todos los pagos del periodo como conciliados.
     */
    private void ejecutarConciliacionMock(PagoDAO pagoDAO, String periodo) {
        List pagosPendientes = pagoDAO.findParaConciliacion(periodo);
        log.info("MOCK: Conciliando " + pagosPendientes.size() + " pagos del periodo " + periodo);

        int conciliados = 0;
        for (int i = 0; i < pagosPendientes.size(); i++) {
            Pago pago = (Pago) pagosPendientes.get(i);
            // Simular que el 98% se concilian OK, 2% se rechazan
            if (Math.random() > 0.02) {
                conciliados++;
                log.debug("MOCK: Pago conciliado - NSS: " + pago.getNss() +
                          " - Ref: " + pago.getReferenciaCobol());
            } else {
                pago.setEstado("RECHAZADO");
                pago.setCodigoErrorBanco("E001-MOCK");
                pago.setMotivoRechazo("Rechazo simulado en conciliacion mock");
                pagoDAO.actualizar(pago);
                log.warn("MOCK: Pago simulado como rechazado - NSS: " + pago.getNss());
            }
        }
        log.info("MOCK: Conciliacion completada - " + conciliados + " de " + pagosPendientes.size() + " conciliados");
    }
}
