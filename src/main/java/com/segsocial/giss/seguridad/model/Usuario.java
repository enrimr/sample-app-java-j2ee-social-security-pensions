package com.segsocial.giss.seguridad.model;

import com.segsocial.giss.common.model.BaseEntity;
import java.util.Date;

/**
 * Entidad que representa un usuario del sistema GISS.
 * Los usuarios son funcionarios de la Seguridad Social con diferentes niveles de acceso.
 *
 * Roles del sistema:
 * - FUNCIONARIO: acceso de lectura y tramitacion basica
 * - SUPERVISOR: puede aprobar/denegar pensiones y ver informes
 * - ADMIN: acceso total incluyendo gestion de usuarios y batch
 *
 * El password se almacena como hash SHA-256 en hexadecimal.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class Usuario extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String  login;
    private String  passwordHash;       // SHA-256 en hexadecimal
    private String  nombre;
    private String  apellidos;
    private String  email;
    private String  rol;                // FUNCIONARIO, SUPERVISOR, ADMIN
    private String  dependencia;        // Direccion Provincial o Unidad administrativa
    private String  codigoFuncionario;  // Identificador interno

    // Control de acceso
    private boolean activo;
    private boolean bloqueado;
    private int     intentosFallidos;
    private Date    fechaUltimoAcceso;
    private Date    fechaBloqueo;
    private String  ipUltimoAcceso;

    // Auditoria de cuenta
    private Date    fechaCreacionCuenta;
    private Date    fechaCaducidadPassword; // Cada 90 dias

    public Usuario() {
        super();
        this.activo = true;
        this.bloqueado = false;
        this.intentosFallidos = 0;
        this.fechaCreacionCuenta = new Date();
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = (login != null) ? login.toLowerCase().trim() : null;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getDependencia() {
        return dependencia;
    }

    public void setDependencia(String dependencia) {
        this.dependencia = dependencia;
    }

    public String getCodigoFuncionario() {
        return codigoFuncionario;
    }

    public void setCodigoFuncionario(String codigoFuncionario) {
        this.codigoFuncionario = codigoFuncionario;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    public void setIntentosFallidos(int intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    public Date getFechaUltimoAcceso() {
        return fechaUltimoAcceso;
    }

    public void setFechaUltimoAcceso(Date fechaUltimoAcceso) {
        this.fechaUltimoAcceso = fechaUltimoAcceso;
    }

    public Date getFechaBloqueo() {
        return fechaBloqueo;
    }

    public void setFechaBloqueo(Date fechaBloqueo) {
        this.fechaBloqueo = fechaBloqueo;
    }

    public String getIpUltimoAcceso() {
        return ipUltimoAcceso;
    }

    public void setIpUltimoAcceso(String ipUltimoAcceso) {
        this.ipUltimoAcceso = ipUltimoAcceso;
    }

    public Date getFechaCreacionCuenta() {
        return fechaCreacionCuenta;
    }

    public void setFechaCreacionCuenta(Date fechaCreacionCuenta) {
        this.fechaCreacionCuenta = fechaCreacionCuenta;
    }

    public Date getFechaCaducidadPassword() {
        return fechaCaducidadPassword;
    }

    public void setFechaCaducidadPassword(Date fechaCaducidadPassword) {
        this.fechaCaducidadPassword = fechaCaducidadPassword;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(rol);
    }

    public boolean isSupervisor() {
        return "SUPERVISOR".equals(rol) || isAdmin();
    }

    public String toString() {
        return "Usuario{login='" + login + "', rol='" + rol + "', activo=" + activo + "}";
    }
}
