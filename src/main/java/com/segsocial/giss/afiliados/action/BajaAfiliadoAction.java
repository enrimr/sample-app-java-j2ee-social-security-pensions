package com.segsocial.giss.afiliados.action;

import com.segsocial.giss.afiliados.ejb.AfiliadoLocal;
import com.segsocial.giss.afiliados.ejb.AfiliadoLocalHome;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.ServiceLocator;
import com.segsocial.giss.common.exception.AfiliadoNoEncontradoException;
import com.segsocial.giss.seguridad.model.Usuario;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessages;
import org.apache.struts.action.ActionMessage;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Action de Struts para tramitar la baja de un afiliado.
 * Accesible para roles FUNCIONARIO, SUPERVISOR y ADMIN.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class BajaAfiliadoAction extends Action {

    private static final Logger log = Logger.getLogger(BajaAfiliadoAction.class);

    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession(false);
        if (session == null) {
            return mapping.findForward("login");
        }

        Usuario usuario = (Usuario) session.getAttribute(Constants.SESION_USUARIO);
        if (usuario == null) {
            return mapping.findForward("login");
        }

        String nss    = request.getParameter("nss");
        String causa  = request.getParameter("causa");
        String motivo = request.getParameter("motivo");

        if (nss == null || nss.trim().length() == 0) {
            ActionMessages errors = new ActionMessages();
            errors.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.afiliado.nss.requerido"));
            saveErrors(request, errors);
            return mapping.findForward("formulario");
        }

        try {
            AfiliadoLocalHome home = (AfiliadoLocalHome) ServiceLocator.getInstance()
                    .getLocalHome(Constants.JNDI_AFILIADO_LOCAL_HOME);
            AfiliadoLocal ejb = home.create();

            ejb.darBaja(nss, causa != null ? causa : "VOLUNTARIA",
                        motivo, usuario.getLogin());

            request.setAttribute("nssAfiliado", nss);
            request.setAttribute("mensajeOk", "Baja tramitada correctamente para NSS: " + nss);
            log.info("Baja de afiliado NSS=" + nss + " tramitada por " + usuario.getLogin());

            return mapping.findForward("exito");

        } catch (AfiliadoNoEncontradoException e) {
            ActionMessages errors = new ActionMessages();
            errors.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.afiliado.no.encontrado", nss));
            saveErrors(request, errors);
            return mapping.findForward("formulario");
        } catch (Exception e) {
            log.error("Error al dar de baja afiliado NSS=" + nss, e);
            ActionMessages errors = new ActionMessages();
            errors.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.general.sistema"));
            saveErrors(request, errors);
            return mapping.findForward("error");
        }
    }
}
