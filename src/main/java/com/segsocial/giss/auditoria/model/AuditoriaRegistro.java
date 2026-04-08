package com.segsocial.giss.auditoria.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.util.Date;

/**
 * Registro de auditoria de operaciones realizadas en el sistema GISS.
 * Se guarda cada accion significativa: altas, bajas, modificaciones, resoluciones, pagos...
 *
 * NOTA: La transaccion de auditoria usa RequiresNew para garantizar que el registro
 * se persiste incluso si la transaccion principal hace rollback.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class AuditoriaRegistro extends BaseEntity {

    private static final long serialVersionUID = 1L;

    // Acciones predefinidas
    public static final String ACCION_ALTA_AFILIADO       = "ALTA_AFILIADO";
    public static final String ACCION_BAJA_AFILIADO       = "BAJA_AFILIADO";
    public static final String ACCION_MOD_AFILIADO        = "MODIFICACION_AFILIADO";
    public static final String ACCION_SOLICITUD_PENSION   = "SOLICITUD_PENSION";
    public static final String ACCION_APROBACION_PENSION  = "APROBACION_PENSION";
    public static final String ACCION_DENEGACION_PENSION  = "DENEGACION_PENSION";
    public static final String ACCION_SUSPENSION_PENSION  = "SUSPENSION_PENSION";
    public static final String ACCION_PAGO_PROCESADO      = "PAGO_PROCESADO";
    public static final String ACCION_PAGO_RECHAZADO      = "PAGO_RECHAZADO";
    public static final String ACCION_LOGIN               = "LOGIN";
    public static final String ACCION_LOGIN_FALLIDO       = "LOGIN_FALLIDO";
    public static final String ACCION_LOGOUT              = "LOGOUT";
    public static final String ACCION_BATCH_INICIO        = "BATCH_INICIO";
    public static final String ACCION_BATCH_FIN           = "BATCH_FIN";
    public static final String ACCION_BATCH_ERROR         = "BATCH_ERROR";
    public static final String ACCION_CONSULTA_CICS       = "CONSULTA_CICS";

    private Date   fechaHora;
    private String login;               // Usuario que realizo la accion
    private String accion;              // Tipo de accion (ver constantes)
    private String nssAfectado;         // NSS del ciudadano afectado
    private String detalles;            // Descripcion detallada (puede ser CLOB)
    private String ipOrigen;            // Direccion IP del cliente
    private String resultado;           // OK, ERROR
    private String codigoError;         // Codigo de error si resultado=ERROR
    private String sessionId;           // ID de sesion HTTP

    public AuditoriaRegistro() {
        super();
        this.fechaHora = new Date();
        this.resultado = "OK";
    }

    public Date getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Date fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getNssAfectado() {
        return nssAfectado;
    }

    public void setNssAfectado(String nssAfectado) {
        this.nssAfectado = nssAfectado;
    }

    public String getDetalles() {
        return detalles;
    }

    public void setDetalles(String detalles) {
        this.detalles = detalles;
    }

    public String getIpOrigen() {
        return ipOrigen;
    }

    public void setIpOrigen(String ipOrigen) {
        this.ipOrigen = ipOrigen;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getCodigoError() {
        return codigoError;
    }

    public void setCodigoError(String codigoError) {
        this.codigoError = codigoError;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public boolean isError() {
        return "ERROR".equals(resultado);
    }

    public String toString() {
        return "AuditoriaRegistro{fecha=" + fechaHora + ", login='" + login +
               "', accion='" + accion + "', nss='" + nssAfectado + "', resultado='" + resultado + "'}";
    }
}
