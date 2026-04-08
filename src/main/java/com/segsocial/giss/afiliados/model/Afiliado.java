package com.segsocial.giss.afiliados.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.util.Date;

/**
 * Entidad de dominio que representa a un Afiliado al sistema de Seguridad Social.
 *
 * Un afiliado es toda persona que, en razon de su actividad, queda incluida en el
 * campo de aplicacion del sistema de Seguridad Social espanol.
 *
 * El Numero de Seguridad Social (NSS) es el identificador unico del afiliado,
 * asignado de forma vitalicia e intransferible.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class Afiliado extends BaseEntity {

    private static final long serialVersionUID = 1L;

    // Identificador unico - Numero de Seguridad Social (12 digitos)
    private String nss;

    // Datos personales
    private String nif;
    private String nombre;
    private String apellido1;
    private String apellido2;
    private Date   fechaNacimiento;
    private String sexo;            // 'H' = Hombre, 'M' = Mujer
    private String nacionalidad;    // Codigo ISO pais
    private String estadoCivil;     // SOLTERO, CASADO, VIUDO, DIVORCIADO, SEPARADO

    // Datos de empadronamiento
    private String municipioPadron;
    private String provinciaPadron;
    private String codigoPostalPadron;
    private String domicilio;

    // Datos de contacto
    private String email;
    private String telefonoFijo;
    private String telefonoMovil;

    // Estado en el sistema
    private String estado;          // ALTA, BAJA, BAJA_DEFUNCION
    private Date   fechaAlta;
    private Date   fechaBaja;
    private String causaBaja;

    // Datos bancarios para pago de prestaciones
    private String iban;
    private String entidadBancaria;
    private String codigoBic;

    // Regimen de afiliacion
    private String regimen;         // GENERAL, AUTONOMOS, AGRARIO, EMPLEADOS_HOGAR

    // Datos del ultimo empleo conocido
    private String cccUltimoEmpleador;  // Codigo Cuenta Cotizacion del ultimo empleador

    public Afiliado() {
        super();
        this.estado = "ALTA";
        this.fechaAlta = new Date();
    }

    public String getNss() {
        return nss;
    }

    public void setNss(String nss) {
        this.nss = nss;
    }

    public String getNif() {
        return nif;
    }

    public void setNif(String nif) {
        this.nif = (nif != null) ? nif.toUpperCase().trim() : null;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido1() {
        return apellido1;
    }

    public void setApellido1(String apellido1) {
        this.apellido1 = apellido1;
    }

    public String getApellido2() {
        return apellido2;
    }

    public void setApellido2(String apellido2) {
        this.apellido2 = apellido2;
    }

    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public String getEstadoCivil() {
        return estadoCivil;
    }

    public void setEstadoCivil(String estadoCivil) {
        this.estadoCivil = estadoCivil;
    }

    public String getMunicipioPadron() {
        return municipioPadron;
    }

    public void setMunicipioPadron(String municipioPadron) {
        this.municipioPadron = municipioPadron;
    }

    public String getProvinciaPadron() {
        return provinciaPadron;
    }

    public void setProvinciaPadron(String provinciaPadron) {
        this.provinciaPadron = provinciaPadron;
    }

    public String getCodigoPostalPadron() {
        return codigoPostalPadron;
    }

    public void setCodigoPostalPadron(String codigoPostalPadron) {
        this.codigoPostalPadron = codigoPostalPadron;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefonoFijo() {
        return telefonoFijo;
    }

    public void setTelefonoFijo(String telefonoFijo) {
        this.telefonoFijo = telefonoFijo;
    }

    public String getTelefonoMovil() {
        return telefonoMovil;
    }

    public void setTelefonoMovil(String telefonoMovil) {
        this.telefonoMovil = telefonoMovil;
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

    public String getCausaBaja() {
        return causaBaja;
    }

    public void setCausaBaja(String causaBaja) {
        this.causaBaja = causaBaja;
    }

    public String getIban() {
        return iban;
    }

    public void setIban(String iban) {
        this.iban = (iban != null) ? iban.replaceAll("\\s+", "").toUpperCase() : null;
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

    public String getRegimen() {
        return regimen;
    }

    public void setRegimen(String regimen) {
        this.regimen = regimen;
    }

    public String getCccUltimoEmpleador() {
        return cccUltimoEmpleador;
    }

    public void setCccUltimoEmpleador(String cccUltimoEmpleador) {
        this.cccUltimoEmpleador = cccUltimoEmpleador;
    }

    /**
     * Devuelve el nombre completo del afiliado.
     */
    public String getNombreCompleto() {
        StringBuffer sb = new StringBuffer();
        if (apellido1 != null) sb.append(apellido1);
        if (apellido2 != null && apellido2.trim().length() > 0) {
            sb.append(" ").append(apellido2);
        }
        if (nombre != null) sb.append(", ").append(nombre);
        return sb.toString();
    }

    /**
     * Indica si el afiliado esta en situacion de alta.
     */
    public boolean isEnAlta() {
        return "ALTA".equals(estado);
    }

    public String toString() {
        return "Afiliado{nss='" + nss + "', nif='" + nif + "', nombre='" + getNombreCompleto() + "', estado='" + estado + "'}";
    }
}
