package com.segsocial.giss.notificaciones.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.util.Date;

/**
 * Entidad que representa una notificacion electronica enviada a un ciudadano.
 * Las notificaciones se envian por email a los afiliados para informarles de
 * resoluciones, pagos emitidos, vencimientos, etc.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class Notificacion extends BaseEntity {

    private static final long serialVersionUID = 1L;

    // Estados de envío
    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_ENVIADA   = "ENVIADA";
    public static final String ESTADO_FALLIDA   = "FALLIDA";

    // Tipos de notificacion
    public static final String TIPO_ALTA_CONFIRMADA      = "ALTA_CONFIRMADA";
    public static final String TIPO_BAJA_CONFIRMADA      = "BAJA_CONFIRMADA";
    public static final String TIPO_PENSION_SOLICITADA   = "PENSION_SOLICITADA";
    public static final String TIPO_PENSION_APROBADA     = "PENSION_APROBADA";
    public static final String TIPO_PENSION_DENEGADA     = "PENSION_DENEGADA";
    public static final String TIPO_PAGO_EMITIDO         = "PAGO_EMITIDO";
    public static final String TIPO_CERTIFICADO_VL       = "CERTIFICADO_VIDA_LABORAL";
    public static final String TIPO_AVISO_GENERICO       = "AVISO_GENERICO";
    public static final String TIPO_REVALORIZACION       = "REVALORIZACION_ANUAL";

    private String nss;
    private String tipoNotificacion;

    // Datos del email
    private String destinatarioEmail;
    private String destinatarioNombre;
    private String asunto;
    private String cuerpoHtml;          // Cuerpo en formato HTML
    private String cuerpoTexto;         // Cuerpo en texto plano (alternativa)

    // Estado de envio
    private String estadoEnvio;         // PENDIENTE, ENVIADA, FALLIDA, CANCELADA
    private Date   fechaEnvio;
    private int    intentos;
    private Date   proximoIntento;
    private String errorEnvio;

    // Referencia al origen
    private Long   referenciaId;        // ID del objeto origen (pension, pago, etc.)
    private String tipoReferencia;      // PENSION, PAGO, AFILIADO

    public Notificacion() {
        super();
        this.estadoEnvio = "PENDIENTE";
        this.intentos = 0;
    }

    public String getNss() {
        return nss;
    }

    public void setNss(String nss) {
        this.nss = nss;
    }

    public String getTipoNotificacion() {
        return tipoNotificacion;
    }

    public void setTipoNotificacion(String tipoNotificacion) {
        this.tipoNotificacion = tipoNotificacion;
    }

    public String getDestinatarioEmail() {
        return destinatarioEmail;
    }

    public void setDestinatarioEmail(String destinatarioEmail) {
        this.destinatarioEmail = destinatarioEmail;
    }

    public String getDestinatarioNombre() {
        return destinatarioNombre;
    }

    public void setDestinatarioNombre(String destinatarioNombre) {
        this.destinatarioNombre = destinatarioNombre;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getCuerpoHtml() {
        return cuerpoHtml;
    }

    public void setCuerpoHtml(String cuerpoHtml) {
        this.cuerpoHtml = cuerpoHtml;
    }

    public String getCuerpoTexto() {
        return cuerpoTexto;
    }

    public void setCuerpoTexto(String cuerpoTexto) {
        this.cuerpoTexto = cuerpoTexto;
    }

    public String getEstadoEnvio() {
        return estadoEnvio;
    }

    public void setEstadoEnvio(String estadoEnvio) {
        this.estadoEnvio = estadoEnvio;
    }

    public Date getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(Date fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public int getIntentos() {
        return intentos;
    }

    public void setIntentos(int intentos) {
        this.intentos = intentos;
    }

    public Date getProximoIntento() {
        return proximoIntento;
    }

    public void setProximoIntento(Date proximoIntento) {
        this.proximoIntento = proximoIntento;
    }

    public String getErrorEnvio() {
        return errorEnvio;
    }

    public void setErrorEnvio(String errorEnvio) {
        this.errorEnvio = errorEnvio;
    }

    public Long getReferenciaId() {
        return referenciaId;
    }

    public void setReferenciaId(Long referenciaId) {
        this.referenciaId = referenciaId;
    }

    public String getTipoReferencia() {
        return tipoReferencia;
    }

    public void setTipoReferencia(String tipoReferencia) {
        this.tipoReferencia = tipoReferencia;
    }

    public boolean isPendiente() {
        return "PENDIENTE".equals(estadoEnvio);
    }

    public boolean isEnviada() {
        return "ENVIADA".equals(estadoEnvio);
    }
}
