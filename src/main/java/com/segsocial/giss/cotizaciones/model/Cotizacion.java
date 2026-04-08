package com.segsocial.giss.cotizaciones.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Entidad que representa un periodo de cotizacion de un afiliado a la Seguridad Social.
 *
 * Las cotizaciones son la base del sistema contributivo de pensiones.
 * Cada registro corresponde a un periodo de trabajo y cotizacion con un empleador.
 *
 * La base de cotizacion se divide en:
 * - Base por Contingencias Comunes (BCC): calcula jubilacion, invalidez, IT...
 * - Base por Contingencias Profesionales (BCP): calcula AT/EP, desempleo...
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class Cotizacion extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String     nss;
    private String     cccEmpleador;       // Codigo Cuenta Cotizacion del empleador

    // Periodo de cotizacion
    private Date       periodoDesde;
    private Date       periodoHasta;

    // Bases de cotizacion (en euros/mes)
    private BigDecimal baseContingenciasComunes;       // Base CC mensual
    private BigDecimal baseContingenciasProfesionales; // Base CP mensual
    private BigDecimal basePorDesempleo;               // Base desempleo
    private BigDecimal baseFormacionProfesional;       // Base FP

    // Clasificacion
    private String     grupoTarifa;     // Grupo de cotizacion (01-11): 01=Ing.Grad, 02=Ing.Tec...
    private String     regimen;         // GENERAL, AUTONOMOS, AGRARIO, EMPLEADOS_HOGAR

    // Cuotas calculadas (almacenadas para referencia historica)
    private BigDecimal cuotaEmpresaCC;
    private BigDecimal cuotaTrabajadorCC;
    private BigDecimal cuotaEmpresaCP;
    private BigDecimal cuotaTrabajadorCP;

    // Tipo de jornada
    private String     tipoContrato;    // INDEFINIDO, TEMPORAL, TIEMPO_PARCIAL
    private int        porcentajeJornada; // 100 = completa, 50 = media jornada...

    // Datos de la declaracion
    private String     tipoMovimiento; // A=Alta, B=Baja, V=Variacion
    private Date       fechaDeclaracion;

    public Cotizacion() {
        super();
        this.porcentajeJornada = 100;
    }

    public String getNss() {
        return nss;
    }

    public void setNss(String nss) {
        this.nss = nss;
    }

    public String getCccEmpleador() {
        return cccEmpleador;
    }

    public void setCccEmpleador(String cccEmpleador) {
        this.cccEmpleador = cccEmpleador;
    }

    public Date getPeriodoDesde() {
        return periodoDesde;
    }

    public void setPeriodoDesde(Date periodoDesde) {
        this.periodoDesde = periodoDesde;
    }

    public Date getPeriodoHasta() {
        return periodoHasta;
    }

    public void setPeriodoHasta(Date periodoHasta) {
        this.periodoHasta = periodoHasta;
    }

    public BigDecimal getBaseContingenciasComunes() {
        return baseContingenciasComunes;
    }

    public void setBaseContingenciasComunes(BigDecimal baseContingenciasComunes) {
        this.baseContingenciasComunes = baseContingenciasComunes;
    }

    public BigDecimal getBaseContingenciasProfesionales() {
        return baseContingenciasProfesionales;
    }

    public void setBaseContingenciasProfesionales(BigDecimal baseContingenciasProfesionales) {
        this.baseContingenciasProfesionales = baseContingenciasProfesionales;
    }

    public BigDecimal getBasePorDesempleo() {
        return basePorDesempleo;
    }

    public void setBasePorDesempleo(BigDecimal basePorDesempleo) {
        this.basePorDesempleo = basePorDesempleo;
    }

    public BigDecimal getBaseFormacionProfesional() {
        return baseFormacionProfesional;
    }

    public void setBaseFormacionProfesional(BigDecimal baseFormacionProfesional) {
        this.baseFormacionProfesional = baseFormacionProfesional;
    }

    public String getGrupoTarifa() {
        return grupoTarifa;
    }

    public void setGrupoTarifa(String grupoTarifa) {
        this.grupoTarifa = grupoTarifa;
    }

    public String getRegimen() {
        return regimen;
    }

    public void setRegimen(String regimen) {
        this.regimen = regimen;
    }

    public BigDecimal getCuotaEmpresaCC() {
        return cuotaEmpresaCC;
    }

    public void setCuotaEmpresaCC(BigDecimal cuotaEmpresaCC) {
        this.cuotaEmpresaCC = cuotaEmpresaCC;
    }

    public BigDecimal getCuotaTrabajadorCC() {
        return cuotaTrabajadorCC;
    }

    public void setCuotaTrabajadorCC(BigDecimal cuotaTrabajadorCC) {
        this.cuotaTrabajadorCC = cuotaTrabajadorCC;
    }

    public BigDecimal getCuotaEmpresaCP() {
        return cuotaEmpresaCP;
    }

    public void setCuotaEmpresaCP(BigDecimal cuotaEmpresaCP) {
        this.cuotaEmpresaCP = cuotaEmpresaCP;
    }

    public BigDecimal getCuotaTrabajadorCP() {
        return cuotaTrabajadorCP;
    }

    public void setCuotaTrabajadorCP(BigDecimal cuotaTrabajadorCP) {
        this.cuotaTrabajadorCP = cuotaTrabajadorCP;
    }

    public String getTipoContrato() {
        return tipoContrato;
    }

    public void setTipoContrato(String tipoContrato) {
        this.tipoContrato = tipoContrato;
    }

    public int getPorcentajeJornada() {
        return porcentajeJornada;
    }

    public void setPorcentajeJornada(int porcentajeJornada) {
        this.porcentajeJornada = porcentajeJornada;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public Date getFechaDeclaracion() {
        return fechaDeclaracion;
    }

    public void setFechaDeclaracion(Date fechaDeclaracion) {
        this.fechaDeclaracion = fechaDeclaracion;
    }

    public String toString() {
        return "Cotizacion{nss='" + nss + "', empleador='" + cccEmpleador +
               "', desde=" + periodoDesde + ", hasta=" + periodoHasta +
               ", baseCC=" + baseContingenciasComunes + "}";
    }
}
