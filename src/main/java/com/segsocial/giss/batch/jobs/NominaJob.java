package com.segsocial.giss.batch.jobs;

import com.segsocial.giss.afiliados.dao.AfiliadoDAO;
import com.segsocial.giss.afiliados.model.Afiliado;
import com.segsocial.giss.auditoria.model.AuditoriaRegistro;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.FechaUtil;
import com.segsocial.giss.pagos.dao.PagoDAO;
import com.segsocial.giss.pagos.model.Pago;
import com.segsocial.giss.pensiones.dao.PensionDAO;
import com.segsocial.giss.pensiones.model.Pension;
import com.segsocial.giss.integracion.cobol.PagoNominaCics;
import com.segsocial.giss.integracion.cobol.CicsException;
import com.segsocial.giss.common.util.ImporteUtil;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Job Quartz para el proceso de nomina mensual de pensiones.
 *
 * Este proceso se ejecuta automaticamente el dia 28 de cada mes.
 * Genera y procesa los pagos para todas las pensiones en estado APROBADA.
 *
 * PROCESO:
 * 1. Obtener listado de pensiones activas (estado=APROBADA)
 * 2. Para cada pension, obtener datos del afiliado (IBAN)
 * 3. Calcular importe neto (bruto - IRPF)
 * 4. Verificar que no existe ya pago para el periodo
 * 5. Llamar a transaccion CICS PNOM para ejecutar transferencia bancaria
 * 6. Registrar resultado en base de datos
 * 7. Encolar notificacion email al ciudadano
 *
 * Configuracion Quartz: 0 0 6 28 * ? (dia 28 a las 06:00h)
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class NominaJob implements Job {

    private static final Logger log = Logger.getLogger(NominaJob.class);

    private static final String USUARIO_BATCH = "SISTEMA_BATCH";

    public void execute(JobExecutionContext context) throws JobExecutionException {
        Date inicio = new Date();
        log.info("==========================================================");
        log.info("INICIO JOB NOMINA MENSUAL - " + inicio);
        log.info("==========================================================");

        String periodoNomina = FechaUtil.formatearPeriodo(new Date());

        int totalPensiones  = 0;
        int pagosOk         = 0;
        int pagosError      = 0;
        int pagosOmitidos   = 0;

        PensionDAO     pensionDAO     = new PensionDAO();
        AfiliadoDAO    afiliadoDAO    = new AfiliadoDAO();
        PagoDAO        pagoDAO        = new PagoDAO();
        PagoNominaCics pagoNominaCics = new PagoNominaCics();

        // Registrar inicio en auditoria
        registrarAuditoria(AuditoriaRegistro.ACCION_BATCH_INICIO, Constants.JOB_NOMINA,
            "Iniciando nomina periodo: " + periodoNomina, "OK", null);

        List pensionesActivas = null;
        try {
            pensionesActivas = pensionDAO.findPensionesAprobadas();
            totalPensiones = pensionesActivas.size();
            log.info("Pensiones activas a procesar: " + totalPensiones);
        } catch (Exception e) {
            log.error("Error critico obteniendo pensiones activas", e);
            registrarAuditoria(AuditoriaRegistro.ACCION_BATCH_ERROR, Constants.JOB_NOMINA,
                "Error obteniendo pensiones: " + e.getMessage(), "ERROR", null);
            throw new JobExecutionException("Error critico en nomina: " + e.getMessage(), e, false);
        }

        // Procesar cada pension
        for (int i = 0; i < pensionesActivas.size(); i++) {
            Pension pension = (Pension) pensionesActivas.get(i);
            String nss = pension.getNss();

            try {
                // Verificar si ya existe pago para este periodo
                if (pagoDAO.existePagoParaPeriodo(nss, pension.getId(), periodoNomina)) {
                    log.warn("Pago ya existente para NSS: " + nss + " - Periodo: " + periodoNomina + " - OMITIDO");
                    pagosOmitidos++;
                    continue;
                }

                // Obtener datos bancarios del afiliado
                Afiliado afiliado = null;
                try {
                    afiliado = afiliadoDAO.buscarPorNss(nss);
                } catch (Exception e) {
                    log.error("Afiliado no encontrado para NSS: " + nss + " - OMITIDO");
                    pagosError++;
                    continue;
                }

                if (afiliado.getIban() == null || afiliado.getIban().trim().length() == 0) {
                    log.warn("Afiliado sin IBAN registrado. NSS: " + nss + " - Pension ID: " + pension.getId() + " - OMITIDO");
                    pagosOmitidos++;
                    continue;
                }

                // Calcular IRPF (simplificado)
                BigDecimal importeBruto = pension.getImporteMensual();
                BigDecimal irpf         = calcularIrpfBatch(importeBruto);
                BigDecimal importeNeto  = ImporteUtil.redondear(importeBruto.subtract(irpf));

                // Crear registro de pago
                Pago pago = new Pago();
                pago.setNss(nss);
                pago.setPensionId(pension.getId());
                pago.setTipoPago(Constants.TIPO_PAGO_NOMINA);
                pago.setImporte(importeBruto);
                pago.setImporteIrpf(irpf);
                pago.setImporteNeto(importeNeto);
                pago.setPeriodoNomina(periodoNomina);
                pago.setIbanDestino(afiliado.getIban());
                pago.setEntidadBancaria(afiliado.getEntidadBancaria());
                pago.setEstado(Constants.ESTADO_PAGO_PENDIENTE);
                pago.setUsuarioCreacion(USUARIO_BATCH);
                pagoDAO.guardar(pago);

                // Llamar al CICS para procesar la transferencia bancaria
                try {
                    String refCobol = pagoNominaCics.ejecutarPago(
                        nss,
                        afiliado.getIban(),
                        importeNeto,
                        periodoNomina
                    );

                    pago.setReferenciaCobol(refCobol);
                    pago.setCodigoTransaccion(Constants.CICS_TX_PAGO_NOMINA);
                    pago.setEstado(Constants.ESTADO_PAGO_PROCESADO);
                    pago.setFechaPago(new Date());
                    pago.setFechaProcesado(new Date());
                    pagoDAO.actualizar(pago);

                    // Actualizar ultimo periodo pagado en la pension
                    pension.setPeriodoUltimoPago(periodoNomina);
                    pension.setPagosMensualesRealizados(
                        new Integer(pension.getPagosMensualesRealizados().intValue() + 1));
                    pensionDAO.actualizar(pension);

                    pagosOk++;
                    log.info("[" + (i+1) + "/" + totalPensiones + "] NSS: " + nss +
                             " - Importe neto: " + importeNeto + " EUR - Ref CICS: " + refCobol + " - OK");

                } catch (CicsException e) {
                    log.error("[" + (i+1) + "/" + totalPensiones + "] Error CICS para NSS: " + nss +
                              " - RC: " + e.getCodigoRetornoCics() + " - " + e.getMessage());
                    pago.setEstado(Constants.ESTADO_PAGO_RECHAZADO);
                    pago.setMotivoRechazo(e.getMessage());
                    pago.setFechaProcesado(new Date());
                    pagoDAO.actualizar(pago);
                    pagosError++;
                }

            } catch (Exception e) {
                log.error("Error inesperado procesando NSS: " + nss, e);
                pagosError++;
            }
        }

        // Resumen de ejecucion
        long duracionMs = new Date().getTime() - inicio.getTime();
        String resumen = "NOMINA " + periodoNomina +
                         " - Total: " + totalPensiones +
                         " - OK: " + pagosOk +
                         " - Error: " + pagosError +
                         " - Omitidos: " + pagosOmitidos +
                         " - Duracion: " + duracionMs + "ms";

        log.info("==========================================================");
        log.info("FIN JOB NOMINA MENSUAL");
        log.info(resumen);
        log.info("==========================================================");

        registrarAuditoria(AuditoriaRegistro.ACCION_BATCH_FIN, Constants.JOB_NOMINA, resumen,
            pagosError > 0 ? "PARCIAL" : "OK", null);
    }

    /**
     * Calculo simplificado de IRPF para batch.
     * Tasa fija del 15% para pensiones superiores al minimo exento.
     */
    private BigDecimal calcularIrpfBatch(BigDecimal importeMensual) {
        if (importeMensual == null) return BigDecimal.ZERO;
        BigDecimal importeAnual = importeMensual.multiply(new BigDecimal("14"));
        if (importeAnual.compareTo(new BigDecimal("9195.78")) <= 0) {
            return BigDecimal.ZERO;
        }
        return ImporteUtil.redondear(importeMensual.multiply(new BigDecimal("0.15")));
    }

    private void registrarAuditoria(String accion, String jobName, String detalles,
                                     String resultado, String error) {
        // En produccion: llamar al EJB de Auditoria via JNDI
        // Aqui simplificado con log
        log.info("AUDITORIA [" + accion + "] Job: " + jobName +
                 " - Resultado: " + resultado + " - " + detalles);
    }
}
