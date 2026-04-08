package com.segsocial.giss.seguridad.action;

import com.segsocial.giss.auditoria.model.AuditoriaRegistro;
import com.segsocial.giss.common.exception.SeguridadException;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.ServiceLocator;
import com.segsocial.giss.seguridad.ejb.SeguridadLocal;
import com.segsocial.giss.seguridad.ejb.SeguridadLocalHome;
import com.segsocial.giss.seguridad.form.LoginForm;
import com.segsocial.giss.seguridad.model.Usuario;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionErrors;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessage;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Action Struts para el proceso de login de funcionarios.
 *
 * Flujo:
 * 1. Validar el formulario de login (LoginForm.validate())
 * 2. Llamar al EJB SeguridadBean.autenticar()
 * 3. Guardar Usuario en sesion HTTP
 * 4. Registrar acceso en auditoria
 * 5. Redirigir al menu principal segun rol
 *
 * Forwards definidos en struts-config.xml:
 * - "exito"       -> /jsp/menu.jsp (autenticacion correcta)
 * - "fracaso"     -> /jsp/seguridad/login.jsp (credenciales incorrectas)
 * - "bloqueado"   -> /jsp/seguridad/login.jsp (cuenta bloqueada)
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class LoginAction extends Action {

    private static final Logger log = Logger.getLogger(LoginAction.class);

    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request, HttpServletResponse response)
            throws Exception {

        LoginForm loginForm = (LoginForm) form;
        ActionErrors errors = new ActionErrors();

        String login    = loginForm.getLogin();
        String password = loginForm.getPassword();

        log.info("Intento de login desde IP: " + request.getRemoteAddr() + " - Login: " + login);

        SeguridadLocal seguridadEjb = null;
        try {
            // Obtener EJB de seguridad via ServiceLocator
            SeguridadLocalHome home = (SeguridadLocalHome) ServiceLocator.getInstance()
                .getLocalHome(Constants.JNDI_SEGURIDAD_LOCAL_HOME);
            seguridadEjb = home.create();

            // Autenticar
            Usuario usuario = seguridadEjb.autenticar(login, password);

            // Crear/renovar sesion HTTP (prevenir session fixation)
            HttpSession sesionAntigua = request.getSession(false);
            if (sesionAntigua != null) {
                sesionAntigua.invalidate();
            }
            HttpSession sesion = request.getSession(true);

            // Guardar usuario en sesion
            sesion.setAttribute(Constants.SESION_USUARIO, usuario);
            sesion.setAttribute(Constants.SESION_ULTIMO_ACCESO, new java.util.Date());

            // Guardar IP en sesion para control
            sesion.setAttribute("ipAcceso", request.getRemoteAddr());

            log.info("Login exitoso - Usuario: " + login + " - Rol: " + usuario.getRol() +
                     " - IP: " + request.getRemoteAddr());

            // Verificar si habia una URL pendiente de acceso
            String urlOriginal = (String) sesion.getAttribute("urlOriginal");
            if (urlOriginal != null && urlOriginal.trim().length() > 0) {
                sesion.removeAttribute("urlOriginal");
                response.sendRedirect(request.getContextPath() + urlOriginal);
                return null;
            }

            // Redirigir al menu principal
            return mapping.findForward("exito");

        } catch (SeguridadException e) {
            log.warn("Login fallido - Usuario: " + login + " - Causa: " + e.getMessage());

            if (SeguridadException.CUENTA_BLOQUEADA.equals(e.getCodigoError())) {
                errors.add("login", new ActionMessage("error.login.bloqueado"));
                saveErrors(request, errors);
                return mapping.findForward("bloqueado");
            }

            errors.add("login", new ActionMessage("error.login.credenciales"));
            saveErrors(request, errors);
            return mapping.findForward("fracaso");

        } catch (Exception e) {
            log.error("Error inesperado en proceso de login para usuario: " + login, e);
            errors.add("login", new ActionMessage("error.login.sistema"));
            saveErrors(request, errors);
            return mapping.findForward("fracaso");
        }
    }
}
