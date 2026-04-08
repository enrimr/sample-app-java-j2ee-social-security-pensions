package com.segsocial.giss.pensiones.form;

import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionMessage;
import javax.servlet.http.HttpServletRequest;

/**
 * ActionForm de Struts para la solicitud de pensiones.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PensionForm extends ActionForm {

    private String nss;
    private String tipoPension;
    private String motivoSolicitud;
    private String gradoIncapacidad;
    private String nssCausante;
    private String accion; // "calcular" o "solicitar"

    public ActionErrors validate(ActionMapping mapping, HttpServletRequest request) {
        ActionErrors errors = new ActionErrors();

        if (nss == null || nss.trim().length() == 0) {
            errors.add("nss", new ActionMessage("error.campo.requerido", "NSS"));
        } else if (!nss.trim().matches("[0-9]{12}")) {
            errors.add("nss", new ActionMessage("error.afiliado.nss.formato"));
        }

        if ("solicitar".equals(accion)) {
            if (tipoPension == null || tipoPension.trim().length() == 0) {
                errors.add("tipoPension", new ActionMessage("error.campo.requerido", "Tipo de pensión"));
            }

            if ("VIUDEDAD".equals(tipoPension) || "ORFANDAD".equals(tipoPension)) {
                if (nssCausante == null || nssCausante.trim().length() == 0) {
                    errors.add("nssCausante", new ActionMessage("error.pension.nss.causante.requerido"));
                }
            }

            if ("INVALIDEZ".equals(tipoPension)) {
                if (gradoIncapacidad == null || gradoIncapacidad.trim().length() == 0) {
                    errors.add("gradoIncapacidad",
                            new ActionMessage("error.pension.grado.incapacidad.requerido"));
                }
            }
        }

        return errors;
    }

    public void reset(ActionMapping mapping, HttpServletRequest request) {
        nss = null;
        tipoPension = null;
        motivoSolicitud = null;
        gradoIncapacidad = null;
        nssCausante = null;
        accion = null;
    }

    // Getters y setters
    public String getNss() { return nss; }
    public void setNss(String nss) { this.nss = nss; }

    public String getTipoPension() { return tipoPension; }
    public void setTipoPension(String tipoPension) { this.tipoPension = tipoPension; }

    public String getMotivoSolicitud() { return motivoSolicitud; }
    public void setMotivoSolicitud(String motivoSolicitud) {
        this.motivoSolicitud = motivoSolicitud;
    }

    public String getGradoIncapacidad() { return gradoIncapacidad; }
    public void setGradoIncapacidad(String gradoIncapacidad) {
        this.gradoIncapacidad = gradoIncapacidad;
    }

    public String getNssCausante() { return nssCausante; }
    public void setNssCausante(String nssCausante) { this.nssCausante = nssCausante; }

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
}
