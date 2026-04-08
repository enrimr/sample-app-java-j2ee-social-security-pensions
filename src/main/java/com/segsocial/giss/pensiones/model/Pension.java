package com.segsocial.giss.pensiones.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Entidad de dominio que representa una Pension de la Seguridad Social.
 *
 * Los tipos de pension contemplados son:
 * - JUBILACION: pension contributiva de vejez por haber alcanzado la edad de jubilacion
 * - INVALIDEZ: incapacidad permanente total, absoluta o gran invalidez
 * - VIUDEDAD: prestacion al conyuge superviviente
 * - ORFANDAD: prestacion a los hijos del causante fallecido
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class Pension extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long       id;
    private String     nss;                 // FK afiliado beneficiario
    private String     nssCausante;         // Para viudedad/orfandad: NSS del causante

    // Tipo y estado
    private String     tipoPension;         // JUBILACION, INVALIDEZ, VIUDEDAD, ORFANDAD
    private String     estado;              // SOLICITADA, EN_TRAMITE, APROBADA, DENEGADA, SUSPENDIDA

    // Fechas del expediente
    private Date       fechaSolicitud;
    private Date       fechaInicioPrestacion;
    private Date       fechaResolucion;
    private Date       fechaSuspension;

    // Datos del calculo
    private BigDecimal importeMensual;              // Importe mensual aprobado en euros
    private BigDecimal baseReguladora;              // Base reguladora calculada
    private double     porcentajeContributivo;      // Porcentaje aplicado (0.0 - 1.0)
    private int        anyosCotizados;              // Anyos de cotizacion computados
    private int        mesesCotizados;              // Meses totales cotizados

    // Datos de la resolucion
    private Long       expedienteId;
    private String     motivoSolicitud;
    private String     motivoDenegacion;
    private String     funcionarioResolutor;

    // Control de pagos
    private String     periodoUltimoPago;           // formato yyyy-MM
    private Integer    pagosMensualesRealizados;

    public Pension() {
        super();
        this.estado = "SOLICITADA";
        this.fechaSolicitud = new Date();
        this.pagosMensualesRealizados = new Integer(0);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNss() {
        return nss;
    }

    public void setNss(String nss) {
        this.nss = nss;
    }

    public String getNssCausante() {
        return nssCausante;
    }

    public void setNssCausante(String nssCausante) {
        this.nssCausante = nssCausante;
    }

    public String getTipoPension() {
        return tipoPension;
    }

    public void setTipoPension(String tipoPension) {
        this.tipoPension = tipoPension;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public Date getFechaInicioPrestacion() {
        return fechaInicioPrestacion;
    }

    public void setFechaInicioPrestacion(Date fechaInicioPrestacion) {
        this.fechaInicioPrestacion = fechaInicioPrestacion;
    }

    public Date getFechaResolucion() {
        return fechaResolucion;
    }

    public void setFechaResolucion(Date fechaResolucion) {
        this.fechaResolucion = fechaResolucion;
    }

    public Date getFechaSuspension() {
        return fechaSuspension;
    }

    public void setFechaSuspension(Date fechaSuspension) {
        this.fechaSuspension = fechaSuspension;
    }

    public BigDecimal getImporteMensual() {
        return importeMensual;
    }

    public void setImporteMensual(BigDecimal importeMensual) {
        this.importeMensual = importeMensual;
    }

    public BigDecimal getBaseReguladora() {
        return baseReguladora;
    }

    public void setBaseReguladora(BigDecimal baseReguladora) {
        this.baseReguladora = baseReguladora;
    }

    public double getPorcentajeContributivo() {
        return porcentajeContributivo;
    }

    public void setPorcentajeContributivo(double porcentajeContributivo) {
        this.porcentajeContributivo = porcentajeContributivo;
    }

    public int getAnyosCotizados() {
        return anyosCotizados;
    }

    public void setAnyosCotizados(int anyosCotizados) {
        this.anyosCotizados = anyosCotizados;
    }

    public int getMesesCotizados() {
        return mesesCotizados;
    }

    public void setMesesCotizados(int mesesCotizados) {
        this.mesesCotizados = mesesCotizados;
    }

    public Long getExpedienteId() {
        return expedienteId;
    }

    public void setExpedienteId(Long expedienteId) {
        this.expedienteId = expedienteId;
    }

    public String getMotivoSolicitud() {
        return motivoSolicitud;
    }

    public void setMotivoSolicitud(String motivoSolicitud) {
        this.motivoSolicitud = motivoSolicitud;
    }

    public String getMotivoDenegacion() {
        return motivoDenegacion;
    }

    public void setMotivoDenegacion(String motivoDenegacion) {
        this.motivoDenegacion = motivoDenegacion;
    }

    public String getFuncionarioResolutor() {
        return funcionarioResolutor;
    }

    public void setFuncionarioResolutor(String funcionarioResolutor) {
        this.funcionarioResolutor = funcionarioResolutor;
    }

    public String getPeriodoUltimoPago() {
        return periodoUltimoPago;
    }

    public void setPeriodoUltimoPago(String periodoUltimoPago) {
        this.periodoUltimoPago = periodoUltimoPago;
    }

    public Integer getPagosMensualesRealizados() {
        return pagosMensualesRealizados;
    }

    public void setPagosMensualesRealizados(Integer pagosMensualesRealizados) {
        this.pagosMensualesRealizados = pagosMensualesRealizados;
    }

    /**
     * Verifica si la pension esta activa (aprobada y sin suspension).
     */
    public boolean isActiva() {
        return "APROBADA".equals(estado);
    }

    /**
     * Verifica si la pension es de tipo contributivo (jubilacion o invalidez).
     */
    public boolean isContributiva() {
        return "JUBILACION".equals(tipoPension) || "INVALIDEZ".equals(tipoPension);
    }

    public String toString() {
        return "Pension{id=" + id + ", nss='" + nss + "', tipo='" + tipoPension +
               "', estado='" + estado + "', importe=" + importeMensual + "}";
    }
}
