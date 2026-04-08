package com.segsocial.giss.pagos.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Entidad que representa un pago de prestacion realizado a un afiliado/beneficiario.
 * Los pagos pueden ser: nomina mensual, paga extraordinaria o devolucion.
 *
 * La trazabilidad con el sistema COBOL se realiza mediante el campo referenciaCobol
 * que almacena el codigo de confirmacion del CICS.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class Pago extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String     nss;
    private Long       pensionId;

    // Tipo y estado del pago
    private String     tipoPago;       // NOMINA, PAGO_EXTRAORDINARIO, DEVOLUCION
    private String     estado;         // PENDIENTE, PROCESADO, RECHAZADO

    // Datos economicos
    private BigDecimal importe;
    private BigDecimal importeIrpf;    // Retencion IRPF aplicada
    private BigDecimal importeNeto;    // Importe a ingresar despues de retenciones

    // Identificacion temporal
    private String     periodoNomina;  // formato yyyy-MM (para nominas)
    private Date       fechaPago;      // Fecha efectiva de pago
    private Date       fechaProcesado; // Fecha en que fue procesado por el batch

    // Datos bancarios del pago
    private String     ibanDestino;
    private String     entidadBancaria;
    private String     codigoBic;

    // Trazabilidad COBOL/CICS
    private String     referenciaCobol;    // Codigo de confirmacion CICS
    private String     codigoTransaccion;  // Codigo de transaccion CICS usada

    // Datos de error en caso de rechazo
    private String     motivoRechazo;
    private String     codigoErrorBanco;

    public Pago() {
        super();
        this.estado = "PENDIENTE";
    }

    public String getNss() {
        return nss;
    }

    public void setNss(String nss) {
        this.nss = nss;
    }

    public Long getPensionId() {
        return pensionId;
    }

    public void setPensionId(Long pensionId) {
        this.pensionId = pensionId;
    }

    public String getTipoPago() {
        return tipoPago;
    }

    public void setTipoPago(String tipoPago) {
        this.tipoPago = tipoPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }

    public BigDecimal getImporteIrpf() {
        return importeIrpf;
    }

    public void setImporteIrpf(BigDecimal importeIrpf) {
        this.importeIrpf = importeIrpf;
    }

    public BigDecimal getImporteNeto() {
        return importeNeto;
    }

    public void setImporteNeto(BigDecimal importeNeto) {
        this.importeNeto = importeNeto;
    }

    public String getPeriodoNomina() {
        return periodoNomina;
    }

    public void setPeriodoNomina(String periodoNomina) {
        this.periodoNomina = periodoNomina;
    }

    public Date getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(Date fechaPago) {
        this.fechaPago = fechaPago;
    }

    public Date getFechaProcesado() {
        return fechaProcesado;
    }

    public void setFechaProcesado(Date fechaProcesado) {
        this.fechaProcesado = fechaProcesado;
    }

    public String getIbanDestino() {
        return ibanDestino;
    }

    public void setIbanDestino(String ibanDestino) {
        this.ibanDestino = ibanDestino;
    }

    public String getEntidadBancaria() {
        return entidadBancaria;
    }

    public void setEntidadBancaria(String entidadBancaria) {
        this.entidadBancaria = entidadBancaria;
    }

    public String getCodigoBic() {
        return codigoBic;
    }

    public void setCodigoBic(String codigoBic) {
        this.codigoBic = codigoBic;
    }

    public String getReferenciaCobol() {
        return referenciaCobol;
    }

    public void setReferenciaCobol(String referenciaCobol) {
        this.referenciaCobol = referenciaCobol;
    }

    public String getCodigoTransaccion() {
        return codigoTransaccion;
    }

    public void setCodigoTransaccion(String codigoTransaccion) {
        this.codigoTransaccion = codigoTransaccion;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public void setMotivoRechazo(String motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }

    public String getCodigoErrorBanco() {
        return codigoErrorBanco;
    }

    public void setCodigoErrorBanco(String codigoErrorBanco) {
        this.codigoErrorBanco = codigoErrorBanco;
    }

    public boolean isProcesado() {
        return "PROCESADO".equals(estado);
    }

    public boolean isRechazado() {
        return "RECHAZADO".equals(estado);
    }

    public String toString() {
        return "Pago{id=" + getId() + ", nss='" + nss + "', tipo='" + tipoPago +
               "', importe=" + importe + ", periodo='" + periodoNomina + "', estado='" + estado + "'}";
    }
}
