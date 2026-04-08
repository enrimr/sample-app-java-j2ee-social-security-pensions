package com.segsocial.giss.seguridad.action;

import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.seguridad.model.Usuario;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Action de Struts para cerrar la sesión del usuario.
 * Invalida la sesión HTTP y redirige al login.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class LogoutAction extends Action {

    private static final Logger log = Logger.getLogger(LogoutAction.class);

    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession(false);

        if (session != null) {
            Usuario usuario = (Usuario) session.getAttribute(Constants.SESION_USUARIO);
            if (usuario != null) {
                log.info("Cerrando sesion para usuario: " + usuario.getLogin()
                        + " IP=" + request.getRemoteAddr());
            }
            // Invalidar la sesión completamente
            session.invalidate();
        }

        // Cabeceras para evitar caché del navegador
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        return mapping.findForward("login");
    }
}
