package com.segsocial.giss.empleadores.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.util.Date;

/**
 * Entidad que representa a un Empleador (empresa cotizante) en la Seguridad Social.
 * Se identifica mediante el Codigo de Cuenta de Cotizacion (CCC).
 *
 * El CCC tiene formato: PP-EEEEEEEE-DD donde:
 *   PP = Provincia (2 digitos)
 *   EEEEEEEE = Numero empresa (8 digitos)
 *   DD = Digito de control (2 digitos)
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class Empleador extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String ccc;           // Codigo Cuenta Cotizacion (identificador unico)
    private String nif;           // NIF de la empresa
    private String razonSocial;
    private String nombreComercial;

    // Direccion fiscal
    private String domicilio;
    private String municipio;
    private String provincia;
    private String codigoPostal;
    private String pais;

    // Datos de contacto
    private String telefono;
    private String fax;
    private String email;
    private String personaContacto;

    // Regimen y actividad
    private String regimen;       // GENERAL, AGRARIO, EMPLEADOS_HOGAR
    private String cnae;          // Clasificacion Nacional de Actividades Economicas
    private String tipoEmpresa;   // SA, SL, SL_UNIPERSONAL, COOPERATIVA, AUTONOMO...

    // Estado
    private String estado;        // ACTIVO, BAJA
    private Date   fechaAlta;
    private Date   fechaBaja;

    // Estadisticas (calculadas en batch)
    private int    numeroTrabajadoresActuales;
    private int    numeroAfiliados;

    public Empleador() {
        super();
        this.estado = "ACTIVO";
        this.fechaAlta = new Date();
    }

    public String getCcc() {
        return ccc;
    }

    public void setCcc(String ccc) {
        this.ccc = ccc;
    }

    public String getNif() {
        return nif;
    }

    public void setNif(String nif) {
        this.nif = nif;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public void setNombreComercial(String nombreComercial) {
        this.nombreComercial = nombreComercial;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getProvincia() {
        return provincia;
    }

    public void setProvincia(String provincia) {
        this.provincia = provincia;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPersonaContacto() {
        return personaContacto;
    }

    public void setPersonaContacto(String personaContacto) {
        this.personaContacto = personaContacto;
    }

    public String getRegimen() {
        return regimen;
    }

    public void setRegimen(String regimen) {
        this.regimen = regimen;
    }

    public String getCnae() {
        return cnae;
    }

    public void setCnae(String cnae) {
        this.cnae = cnae;
    }

    public String getTipoEmpresa() {
        return tipoEmpresa;
    }

    public void setTipoEmpresa(String tipoEmpresa) {
        this.tipoEmpresa = tipoEmpresa;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Date getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(Date fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public int getNumeroTrabajadoresActuales() {
        return numeroTrabajadoresActuales;
    }

    public void setNumeroTrabajadoresActuales(int numeroTrabajadoresActuales) {
        this.numeroTrabajadoresActuales = numeroTrabajadoresActuales;
    }

    public int getNumeroAfiliados() {
        return numeroAfiliados;
    }

    public void setNumeroAfiliados(int numeroAfiliados) {
        this.numeroAfiliados = numeroAfiliados;
    }

    public String toString() {
        return "Empleador{ccc='" + ccc + "', nif='" + nif + "', razonSocial='" + razonSocial + "'}";
    }
}
