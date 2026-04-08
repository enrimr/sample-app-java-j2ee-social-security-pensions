package com.segsocial.giss.common.model;

import java.io.Serializable;
import java.util.Date;

/**
 * Clase base para todas las entidades del dominio GISS.
 * Contiene campos comunes de auditoria de base de datos.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Date fechaCreacion;
    private Date fechaModificacion;
    private Integer version;
    private String usuarioCreacion;
    private String usuarioModificacion;

    public BaseEntity() {
        this.fechaCreacion = new Date();
        this.fechaModificacion = new Date();
        this.version = new Integer(0);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Date getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(Date fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getUsuarioCreacion() {
        return usuarioCreacion;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public String getUsuarioModificacion() {
        return usuarioModificacion;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (!(obj instanceof BaseEntity)) return false;
        BaseEntity other = (BaseEntity) obj;
        if (id == null) return false;
        return id.equals(other.id);
    }

    public int hashCode() {
        if (id == null) return super.hashCode();
        return id.hashCode();
    }
}
