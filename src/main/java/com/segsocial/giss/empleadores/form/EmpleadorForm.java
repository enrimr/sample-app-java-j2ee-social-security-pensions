package com.segsocial.giss.empleadores.form;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionMessage;
import javax.servlet.http.HttpServletRequest;

/**
 * ActionForm de Struts para la gestión de empleadores.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class EmpleadorForm extends ActionForm {

    private String ccc;          // Código Cuenta Cotización (clave primaria)
    private String razonSocial;
    private String nif;          // NIF/CIF del empleador
    private String domicilio;
    private String municipio;
    private String codigoPostal;
    private String provincia;
    private String telefono;
    private String email;
    private String cnae;         // Código CNAE (sector actividad)
    private String regimen;      // Régimen de cotización
    private String numTrabajadores;

    public ActionErrors validate(ActionMapping mapping, HttpServletRequest request) {
        ActionErrors errors = new ActionErrors();

        if (ccc == null || ccc.trim().length() == 0) {
            errors.add("ccc", new ActionMessage("error.campo.requerido", "CCC"));
        }

        if (razonSocial == null || razonSocial.trim().length() == 0) {
            errors.add("razonSocial", new ActionMessage("error.campo.requerido", "Razón Social"));
        }

        if (nif != null && nif.trim().length() > 0) {
            String nifUpper = nif.trim().toUpperCase();
            // NIF empresa: letra + 7 dígitos + dígito control
            if (!nifUpper.matches("[ABCDEFGHJKLMNPQRSUVW][0-9]{7}[0-9A-J]")) {
                errors.add("nif", new ActionMessage("error.empleador.nif.formato"));
            }
        }

        if (codigoPostal != null && codigoPostal.trim().length() > 0) {
            if (!codigoPostal.trim().matches("[0-9]{5}")) {
                errors.add("codigoPostal", new ActionMessage("error.cp.formato"));
            }
        }

        return errors;
    }

    public void reset(ActionMapping mapping, HttpServletRequest request) {
        ccc = null;
        razonSocial = null;
        nif = null;
        domicilio = null;
        municipio = null;
        codigoPostal = null;
        provincia = null;
        telefono = null;
        email = null;
        cnae = null;
        regimen = null;
        numTrabajadores = null;
    }

    // Getters y setters
    public String getCcc() { return ccc; }
    public void setCcc(String ccc) { this.ccc = ccc; }

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getNif() { return nif; }
    public void setNif(String nif) { this.nif = nif; }

    public String getDomicilio() { return domicilio; }
    public void setDomicilio(String domicilio) { this.domicilio = domicilio; }

    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }

    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }

    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCnae() { return cnae; }
    public void setCnae(String cnae) { this.cnae = cnae; }

    public String getRegimen() { return regimen; }
    public void setRegimen(String regimen) { this.regimen = regimen; }

    public String getNumTrabajadores() { return numTrabajadores; }
    public void setNumTrabajadores(String numTrabajadores) {
        this.numTrabajadores = numTrabajadores;
    }
}
