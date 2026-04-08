package com.segsocial.giss.pagos.ejb;

import com.segsocial.giss.common.exception.GissException;
import com.segsocial.giss.common.exception.PagoException;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.ImporteUtil;
import com.segsocial.giss.integracion.cobol.CicsClient;
import com.segsocial.giss.integracion.cobol.PagoNominaCics;
import com.segsocial.giss.pagos.dao.PagoDAO;
import com.segsocial.giss.pagos.model.Pago;
import org.apache.log4j.Logger;

import javax.ejb.CreateException;
import javax.ejb.EJBException;
import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Session Bean Stateless para la gestion de pagos de prestaciones.
 *
 * Coordina el proceso de pago mensual de pensiones, incluyendo:
 * - Validacion de datos bancarios (IBAN)
 * - Llamada al sistema CICS COBOL para ejecutar la transferencia
 * - Registro del resultado en la base de datos
 * - Calculo de retenciones IRPF
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PagoBean implements SessionBean {

    private static final Logger log = Logger.getLogger(PagoBean.class);

    private SessionContext sessionContext;
    private PagoDAO        pagoDAO;
    private PagoNominaCics pagoNominaCics;

    // Tipo de retencion IRPF para pensiones 2008 (simplificado, en realidad es tabla)
    private static final BigDecimal TIPO_RETENCION_IRPF_BASE = new BigDecimal("0.15");

    // =========================================================================
    // METODOS DE NEGOCIO
    // =========================================================================

    /**
     * Procesa el pago de una prestacion a un beneficiario.
     * Llama al sistema CICS para ejecutar la transferencia bancaria.
     *
     * @param pago datos del pago a procesar
     * @throws PagoException si hay error en la transferencia o datos invalidos
     */
    public void procesarPago(Pago pago) throws PagoException, GissException {
        log.info("Procesando pago - NSS: " + pago.getNss() + " - Importe: " + pago.getImporte() +
                 " - Periodo: " + pago.getPeriodoNomina());

        // Validaciones previas
        if (!ImporteUtil.esPositivo(pago.getImporte())) {
            throw new PagoException(PagoException.IMPORTE_NEGATIVO,
                "El importe del pago debe ser positivo: " + pago.getImporte());
        }

        if (pago.getIbanDestino() == null || !pago.getIbanDestino().matches("ES\\d{22}")) {
            throw new PagoException(PagoException.CUENTA_INVALIDA,
                "IBAN de destino invalido: " + pago.getIbanDestino());
        }

        // Verificar que no existe ya pago para ese periodo y pension
        if (pagoDAO.existePagoParaPeriodo(pago.getNss(), pago.getPensionId(), pago.getPeriodoNomina())) {
            throw new PagoException(PagoException.PAGO_DUPLICADO,
                "Ya existe un pago procesado para el periodo " + pago.getPeriodoNomina() +
                " y pension ID: " + pago.getPensionId());
        }

        // Calcular IRPF (simplificado)
        BigDecimal importeIrpf = calcularRetencionIrpf(pago.getImporte());
        BigDecimal importeNeto = pago.getImporte().subtract(importeIrpf);

        pago.setImporteIrpf(importeIrpf);
        pago.setImporteNeto(importeNeto);
        pago.setEstado(Constants.ESTADO_PAGO_PENDIENTE);

        // Guardar el pago en estado PENDIENTE antes de enviar a CICS
        pagoDAO.guardar(pago);

        // Llamada al sistema COBOL/CICS para ejecutar la transferencia
        try {
            String referenciaCobol = pagoNominaCics.ejecutarPago(
                pago.getNss(),
                pago.getIbanDestino(),
                importeNeto,
                pago.getPeriodoNomina()
            );

            // Pago procesado correctamente
            pago.setReferenciaCobol(referenciaCobol);
            pago.setCodigoTransaccion(Constants.CICS_TX_PAGO_NOMINA);
            pago.setEstado(Constants.ESTADO_PAGO_PROCESADO);
            pago.setFechaPago(new Date());
            pago.setFechaProcesado(new Date());
            pago.setFechaModificacion(new Date());

            pagoDAO.actualizar(pago);

            log.info("Pago procesado correctamente. NSS: " + pago.getNss() +
                     " - Importe neto: " + importeNeto +
                     " - Referencia CICS: " + referenciaCobol);

        } catch (Exception e) {
            // Error en CICS - marcar pago como rechazado
            log.error("Error en CICS al procesar pago para NSS " + pago.getNss() + ": " + e.getMessage(), e);

            pago.setEstado(Constants.ESTADO_PAGO_RECHAZADO);
            pago.setMotivoRechazo("Error en sistema CICS: " + e.getMessage());
            pago.setFechaProcesado(new Date());
            pagoDAO.actualizar(pago);

            throw new PagoException(PagoException.ERROR_CICS,
                "Error al ejecutar pago en sistema COBOL/CICS: " + e.getMessage(), e);
        }
    }

    /**
     * Consulta un pago por su ID.
     */
    public Pago consultarPago(Long id) throws GissException {
        Pago pago = (Pago) pagoDAO.buscarPorId(Pago.class, id);
        if (pago == null) {
            throw new GissException("ERR_PAGO_006", "No se encontro pago con ID: " + id);
        }
        return pago;
    }

    /**
     * Obtiene el historial de pagos de un afiliado.
     */
    public List obtenerHistorial(String nss, Date desde, Date hasta) {
        log.debug("Obteniendo historial de pagos para NSS: " + nss);
        return pagoDAO.findPorNssYPeriodo(nss, desde, hasta);
    }

    /**
     * Lista todos los pagos pendientes de un periodo.
     */
    public List listarPendientesPeriodo(String periodo) {
        return pagoDAO.findPendientesPorPeriodo(periodo);
    }

    /**
     * Lista los pagos rechazados para reintento.
     */
    public List listarRechazados() {
        return pagoDAO.findRechazados();
    }

    // =========================================================================
    // METODOS PRIVADOS
    // =========================================================================

    /**
     * Calcula la retencion de IRPF aplicable.
     * En produccion: tabla con tramos segun nivel de renta anual del pensionista.
     * Aqui simplificado con tipo fijo del 15%.
     */
    private BigDecimal calcularRetencionIrpf(BigDecimal importe) {
        // Umbral minimo de retencion: pensiones anuales < 9195,78 EUR estan exentas
        BigDecimal importeAnual = importe.multiply(new BigDecimal("14")); // 14 pagas
        if (importeAnual.compareTo(new BigDecimal("9195.78")) <= 0) {
            return BigDecimal.ZERO;
        }
        return ImporteUtil.redondear(importe.multiply(TIPO_RETENCION_IRPF_BASE));
    }

    // =========================================================================
    // CICLO DE VIDA EJB
    // =========================================================================

    public void ejbCreate() throws CreateException {
        pagoDAO        = new PagoDAO();
        pagoNominaCics = new PagoNominaCics();
    }

    public void ejbRemove() throws EJBException {}
    public void ejbActivate() throws EJBException {}
    public void ejbPassivate() throws EJBException {}

    public void setSessionContext(SessionContext ctx) throws EJBException {
        this.sessionContext = ctx;
    }
}
