package com.segsocial.giss.afiliados.action;

import com.segsocial.giss.afiliados.ejb.AfiliadoLocal;
import com.segsocial.giss.afiliados.ejb.AfiliadoLocalHome;
import com.segsocial.giss.afiliados.form.AfiliadoForm;
import com.segsocial.giss.afiliados.model.Afiliado;
import com.segsocial.giss.auditoria.model.AuditoriaRegistro;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.FechaUtil;
import com.segsocial.giss.common.util.ServiceLocator;
import com.segsocial.giss.notificaciones.model.Notificacion;
import com.segsocial.giss.notificaciones.service.EmailService;
import com.segsocial.giss.seguridad.model.Usuario;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;
import org.apache.struts.action.ActionMessages;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Action Struts para el alta de nuevos afiliados.
 *
 * Flujo:
 * 1. Validar formulario (AfiliadoForm.validate())
 * 2. Mapear AfiliadoForm -> Afiliado
 * 3. Llamar a AfiliadoLocal.darAlta()
 * 4. Encolar notificacion email si el afiliado tiene email
 * 5. Registrar auditoria
 * 6. Mostrar confirmacion con NSS asignado
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class AltaAfiliadoAction extends Action {

    private static final Logger log = Logger.getLogger(AltaAfiliadoAction.class);

    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        AfiliadoForm  afiliadoForm = (AfiliadoForm) form;
        ActionErrors  errors       = new ActionErrors();

        Usuario usuarioSesion = (Usuario) request.getSession().getAttribute(Constants.SESION_USUARIO);

        log.info("Procesando alta de afiliado - NIF: " + afiliadoForm.getNif() +
                 " - Funcionario: " + (usuarioSesion != null ? usuarioSesion.getLogin() : "ANONIMO"));

        try {
            // Mapear formulario a entidad de dominio
            Afiliado afiliado = mapearFormAEntidad(afiliadoForm);

            // Llamar al EJB de afiliados
            AfiliadoLocalHome home = (AfiliadoLocalHome) ServiceLocator.getInstance()
                .getLocalHome(Constants.JNDI_AFILIADO_LOCAL_HOME);
            AfiliadoLocal afiliadoEjb = home.create();

            String nss = afiliadoEjb.darAlta(afiliado);

            // Preparar mensaje de confirmacion
            ActionMessages messages = new ActionMessages();
            messages.add(ActionMessages.GLOBAL_MESSAGE,
                new ActionMessage("msg.alta.afiliado.ok", nss, afiliado.getNombreCompleto()));
            saveMessages(request, messages);

            // Guardar NSS en request para mostrarlo en la confirmacion
            request.setAttribute("nssAsignado", nss);
            request.setAttribute("afiliadoAlta", afiliado);

            // Enviar email de confirmacion si tiene email
            if (afiliado.getEmail() != null && afiliado.getEmail().trim().length() > 0) {
                try {
                    EmailService emailService = new EmailService();
                    Notificacion notif = emailService.crearNotificacionAlta(
                        nss, afiliado.getNombreCompleto(), afiliado.getEmail());
                    emailService.enviar(notif);
                    log.info("Email de confirmacion de alta enviado a: " + afiliado.getEmail());
                } catch (Exception emailEx) {
                    log.warn("No se pudo enviar email de confirmacion de alta. NSS: " + nss +
                             " - Error: " + emailEx.getMessage());
                    // El error de email no debe abortar el alta
                }
            }

            log.info("Alta de afiliado completada correctamente. NSS asignado: " + nss);
            return mapping.findForward("confirmacion");

        } catch (com.segsocial.giss.common.exception.GissException e) {
            log.error("Error de negocio en alta de afiliado: " + e.getMessage());
            errors.add(ActionErrors.GLOBAL_ERROR, new ActionMessage("error.negocio", e.getMessage()));
            saveErrors(request, errors);
            return mapping.findForward("fracaso");

        } catch (Exception e) {
            log.error("Error inesperado en alta de afiliado", e);
            errors.add(ActionErrors.GLOBAL_ERROR, new ActionMessage("error.sistema.generico"));
            saveErrors(request, errors);
            return mapping.findForward("fracaso");
        }
    }

    /**
     * Mapea los campos del formulario Struts a la entidad de dominio Afiliado.
     */
    private Afiliado mapearFormAEntidad(AfiliadoForm form) throws Exception {
        Afiliado afiliado = new Afiliado();

        afiliado.setNif(form.getNif());
        afiliado.setNombre(form.getNombre());
        afiliado.setApellido1(form.getApellido1());
        afiliado.setApellido2(form.getApellido2());
        afiliado.setSexo(form.getSexo());
        afiliado.setNacionalidad(form.getNacionalidad());
        afiliado.setEstadoCivil(form.getEstadoCivil());
        afiliado.setDomicilio(form.getDomicilio());
        afiliado.setMunicipioPadron(form.getMunicipioPadron());
        afiliado.setProvinciaPadron(form.getProvinciaPadron());
        afiliado.setCodigoPostalPadron(form.getCodigoPostalPadron());
        afiliado.setEmail(form.getEmail());
        afiliado.setTelefonoFijo(form.getTelefonoFijo());
        afiliado.setTelefonoMovil(form.getTelefonoMovil());
        afiliado.setRegimen(form.getRegimen());

        if (form.getIban() != null && form.getIban().trim().length() > 0) {
            afiliado.setIban(form.getIban());
        }

        // Parsear fecha de nacimiento
        if (form.getFechaNacimiento() != null && form.getFechaNacimiento().trim().length() > 0) {
            afiliado.setFechaNacimiento(FechaUtil.parseFecha(form.getFechaNacimiento()));
        }

        return afiliado;
    }
}
