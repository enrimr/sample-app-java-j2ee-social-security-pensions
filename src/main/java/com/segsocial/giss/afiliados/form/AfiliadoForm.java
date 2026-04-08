package com.segsocial.giss.afiliados.form;

import com.segsocial.giss.common.util.NssValidator;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;

import javax.servlet.http.HttpServletRequest;
import java.util.regex.Pattern;

/**
 * ActionForm para el formulario de alta/modificacion de afiliados.
 * Contiene validaciones del lado del servidor para todos los campos.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class AfiliadoForm extends ActionForm {

    private static final long serialVersionUID = 1L;

    // Patron NIF espanol (8 digitos + 1 letra)
    private static final Pattern PATRON_NIF = Pattern.compile("^[0-9]{8}[A-Za-z]$");
    // NIE espanol (letra + 7 digitos + letra)
    private static final Pattern PATRON_NIE = Pattern.compile("^[XYZxyz][0-9]{7}[A-Za-z]$");
    // IBAN espanol
    private static final Pattern PATRON_IBAN = Pattern.compile("^ES[0-9]{22}$");
    // Codigo postal espanol
    private static final Pattern PATRON_CP = Pattern.compile("^[0-9]{5}$");

    private String nss;           // Para modificaciones
    private String nif;
    private String nombre;
    private String apellido1;
    private String apellido2;
    private String fechaNacimiento; // dd/MM/yyyy
    private String sexo;
    private String nacionalidad;
    private String estadoCivil;
    private String domicilio;
    private String municipioPadron;
    private String provinciaPadron;
    private String codigoPostalPadron;
    private String email;
    private String telefonoFijo;
    private String telefonoMovil;
    private String iban;
    private String regimen;

    // Campo para distinguir alta/modificacion/baja
    private String accion;

    // Para proceso de baja
    private String causaBaja;
    private String fechaBaja;

    // =========================================================================
    // VALIDACION STRUTS
    // =========================================================================

    public ActionErrors validate(ActionMapping mapping, HttpServletRequest request) {
        ActionErrors errors = new ActionErrors();

        // NIF: obligatorio en alta, validar formato
        if (nif == null || nif.trim().length() == 0) {
            errors.add("nif", new ActionMessage("error.campo.requerido", "NIF"));
        } else {
            String nifLimpio = nif.trim().toUpperCase();
            if (!PATRON_NIF.matcher(nifLimpio).matches() &&
                !PATRON_NIE.matcher(nifLimpio).matches()) {
                errors.add("nif", new ActionMessage("error.afiliado.nif.invalido", nifLimpio));
            }
        }

        // Nombre: obligatorio
        if (nombre == null || nombre.trim().length() == 0) {
            errors.add("nombre", new ActionMessage("error.campo.requerido", "Nombre"));
        } else if (nombre.trim().length() > 50) {
            errors.add("nombre", new ActionMessage("error.campo.longitud.maxima", "Nombre", "50"));
        }

        // Primer apellido: obligatorio
        if (apellido1 == null || apellido1.trim().length() == 0) {
            errors.add("apellido1", new ActionMessage("error.campo.requerido", "Primer apellido"));
        }

        // Fecha de nacimiento: obligatoria y formato valido
        if (fechaNacimiento == null || fechaNacimiento.trim().length() == 0) {
            errors.add("fechaNacimiento", new ActionMessage("error.campo.requerido", "Fecha de nacimiento"));
        } else {
            try {
                com.segsocial.giss.common.util.FechaUtil.parseFecha(fechaNacimiento);
            } catch (Exception e) {
                errors.add("fechaNacimiento",
                    new ActionMessage("error.campo.fecha.invalida", "Fecha de nacimiento"));
            }
        }

        // Email: si se proporciona, validar formato
        if (email != null && email.trim().length() > 0) {
            if (!email.trim().matches("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$")) {
                errors.add("email", new ActionMessage("error.campo.email.invalido"));
            }
        }

        // IBAN: si se proporciona, validar formato
        if (iban != null && iban.trim().length() > 0) {
            String ibanLimpio = iban.trim().replaceAll("\\s+", "").toUpperCase();
            if (!PATRON_IBAN.matcher(ibanLimpio).matches()) {
                errors.add("iban", new ActionMessage("error.campo.iban.invalido"));
            }
        }

        // Codigo postal: si se proporciona, validar formato
        if (codigoPostalPadron != null && codigoPostalPadron.trim().length() > 0) {
            if (!PATRON_CP.matcher(codigoPostalPadron.trim()).matches()) {
                errors.add("codigoPostalPadron",
                    new ActionMessage("error.campo.codigoPostal.invalido"));
            }
        }

        // Municipio: obligatorio
        if (municipioPadron == null || municipioPadron.trim().length() == 0) {
            errors.add("municipioPadron", new ActionMessage("error.campo.requerido", "Municipio de padron"));
        }

        // Regimen: obligatorio
        if (regimen == null || regimen.trim().length() == 0) {
            errors.add("regimen", new ActionMessage("error.campo.requerido", "Regimen de afiliacion"));
        }

        return errors;
    }

    // =========================================================================
    // GETTERS Y SETTERS
    // =========================================================================

    public String getNss() { return nss; }
    public void setNss(String nss) { this.nss = nss; }
    public String getNif() { return nif; }
    public void setNif(String nif) { this.nif = nif; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido1() { return apellido1; }
    public void setApellido1(String apellido1) { this.apellido1 = apellido1; }
    public String getApellido2() { return apellido2; }
    public void setApellido2(String apellido2) { this.apellido2 = apellido2; }
    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }
    public String getEstadoCivil() { return estadoCivil; }
    public void setEstadoCivil(String estadoCivil) { this.estadoCivil = estadoCivil; }
    public String getDomicilio() { return domicilio; }
    public void setDomicilio(String domicilio) { this.domicilio = domicilio; }
    public String getMunicipioPadron() { return municipioPadron; }
    public void setMunicipioPadron(String municipioPadron) { this.municipioPadron = municipioPadron; }
    public String getProvinciaPadron() { return provinciaPadron; }
    public void setProvinciaPadron(String provinciaPadron) { this.provinciaPadron = provinciaPadron; }
    public String getCodigoPostalPadron() { return codigoPostalPadron; }
    public void setCodigoPostalPadron(String cp) { this.codigoPostalPadron = cp; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefonoFijo() { return telefonoFijo; }
    public void setTelefonoFijo(String t) { this.telefonoFijo = t; }
    public String getTelefonoMovil() { return telefonoMovil; }
    public void setTelefonoMovil(String t) { this.telefonoMovil = t; }
    public String getIban() { return iban; }
    public void setIban(String iban) { this.iban = iban; }
    public String getRegimen() { return regimen; }
    public void setRegimen(String regimen) { this.regimen = regimen; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public String getCausaBaja() { return causaBaja; }
    public void setCausaBaja(String causaBaja) { this.causaBaja = causaBaja; }
    public String getFechaBaja() { return fechaBaja; }
    public void setFechaBaja(String fechaBaja) { this.fechaBaja = fechaBaja; }
}
