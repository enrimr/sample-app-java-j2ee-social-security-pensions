package com.segsocial.giss.beneficiarios.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Entidad que representa a un beneficiario de prestaciones derivadas.
 * Los beneficiarios son las personas que reciben pensiones de viudedad u orfandad
 * derivadas del fallecimiento del afiliado causante.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class Beneficiario extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String     nss;                 // NSS propio del beneficiario (si lo tiene)
    private String     nif;                 // NIF del beneficiario
    private String     nssAsegurado;        // NSS del afiliado causante

    // Datos personales
    private String     nombre;
    private String     apellido1;
    private String     apellido2;
    private Date       fechaNacimiento;
    private String     sexo;

    // Vinculo familiar con el causante
    private String     tipoVinculo;     // CONYUGE, HIJO, HUERFANO, PADRE
    private Date       fechaVinculo;    // Fecha del matrimonio, nacimiento, etc.

    // Estado y pension asociada
    private boolean    estaActivo;
    private Long       pensionId;
    private BigDecimal importeMensual;  // Importe que le corresponde
    private double     porcentajePension; // Porcentaje de la base reguladora

    // Datos de baja como beneficiario
    private Date       fechaBaja;
    private String     causaBaja;       // DEFUNCION, MATRIMONIO_HIJO, EDAD_CUMPLIDA, RENUNCIA

    public Beneficiario() {
        super();
        this.estaActivo = true;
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
        this.nif = nif;
    }

    public String getNssAsegurado() {
        return nssAsegurado;
    }

    public void setNssAsegurado(String nssAsegurado) {
        this.nssAsegurado = nssAsegurado;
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

    public String getTipoVinculo() {
        return tipoVinculo;
    }

    public void setTipoVinculo(String tipoVinculo) {
        this.tipoVinculo = tipoVinculo;
    }

    public Date getFechaVinculo() {
        return fechaVinculo;
    }

    public void setFechaVinculo(Date fechaVinculo) {
        this.fechaVinculo = fechaVinculo;
    }

    public boolean isEstaActivo() {
        return estaActivo;
    }

    public void setEstaActivo(boolean estaActivo) {
        this.estaActivo = estaActivo;
    }

    public Long getPensionId() {
        return pensionId;
    }

    public void setPensionId(Long pensionId) {
        this.pensionId = pensionId;
    }

    public BigDecimal getImporteMensual() {
        return importeMensual;
    }

    public void setImporteMensual(BigDecimal importeMensual) {
        this.importeMensual = importeMensual;
    }

    public double getPorcentajePension() {
        return porcentajePension;
    }

    public void setPorcentajePension(double porcentajePension) {
        this.porcentajePension = porcentajePension;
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

    public String getNombreCompleto() {
        return apellido1 + " " + (apellido2 != null ? apellido2 : "") + ", " + nombre;
    }

    public String toString() {
        return "Beneficiario{nif='" + nif + "', nssAsegurado='" + nssAsegurado +
               "', vinculo='" + tipoVinculo + "', activo=" + estaActivo + "}";
    }
}
