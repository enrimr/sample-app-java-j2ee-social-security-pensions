package com.segsocial.giss.pensiones.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Expediente administrativo asociado a una solicitud de pension u otra prestacion.
 * Contiene el historial de estados y documentos adjuntos del proceso de tramitacion.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class Expediente extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String     nss;
    private String     tipo;               // JUBILACION, INVALIDEZ, VIUDEDAD, ORFANDAD, INCAPACIDAD_TEMPORAL
    private String     estado;             // ABIERTO, EN_TRAMITE, PENDIENTE_DOCUMENTACION, RESUELTO, ARCHIVADO
    private Date       fechaApertura;
    private Date       fechaResolucion;
    private Date       fechaArchivo;

    private String     descripcion;
    private String     numeroExpediente;   // Numero de registro oficial: YYYY-PP-NNNNNN
    private String     funcionarioGestor;

    private List       documentos;         // Lista de Documento
    private List       historialEstados;   // Lista de String con el historico de estados

    public Expediente() {
        super();
        this.estado = "ABIERTO";
        this.fechaApertura = new Date();
        this.documentos = new ArrayList();
        this.historialEstados = new ArrayList();
    }

    public String getNss() {
        return nss;
    }

    public void setNss(String nss) {
        this.nss = nss;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        // Registrar cambio en historial
        if (this.estado != null && !this.estado.equals(estado)) {
            historialEstados.add(new Date().toString() + " - Cambio de " + this.estado + " a " + estado);
        }
        this.estado = estado;
    }

    public Date getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(Date fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public Date getFechaResolucion() {
        return fechaResolucion;
    }

    public void setFechaResolucion(Date fechaResolucion) {
        this.fechaResolucion = fechaResolucion;
    }

    public Date getFechaArchivo() {
        return fechaArchivo;
    }

    public void setFechaArchivo(Date fechaArchivo) {
        this.fechaArchivo = fechaArchivo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getNumeroExpediente() {
        return numeroExpediente;
    }

    public void setNumeroExpediente(String numeroExpediente) {
        this.numeroExpediente = numeroExpediente;
    }

    public String getFuncionarioGestor() {
        return funcionarioGestor;
    }

    public void setFuncionarioGestor(String funcionarioGestor) {
        this.funcionarioGestor = funcionarioGestor;
    }

    public List getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List documentos) {
        this.documentos = documentos;
    }

    public List getHistorialEstados() {
        return historialEstados;
    }

    public void setHistorialEstados(List historialEstados) {
        this.historialEstados = historialEstados;
    }

    public String toString() {
        return "Expediente{id=" + getId() + ", numero='" + numeroExpediente +
               "', nss='" + nss + "', estado='" + estado + "'}";
    }
}
