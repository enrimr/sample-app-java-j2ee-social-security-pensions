package com.segsocial.giss.pensiones.action;

import com.segsocial.giss.pensiones.ejb.PensionLocal;
import com.segsocial.giss.pensiones.ejb.PensionLocalHome;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.ServiceLocator;
import com.segsocial.giss.common.exception.PensionException;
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
 * Action de Struts para la resolución de expedientes de pensión.
 * Solo accesible para roles SUPERVISOR y ADMIN.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class ResolucionPensionAction extends Action {

    private static final Logger log = Logger.getLogger(ResolucionPensionAction.class);

    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(Constants.SESION_USUARIO) == null) {
            return mapping.findForward("login");
        }

        Usuario usuario = (Usuario) session.getAttribute(Constants.SESION_USUARIO);

        // Verificar que el usuario tiene rol de supervisor o admin
        if (!Constants.ROL_SUPERVISOR.equals(usuario.getRol())
                && !Constants.ROL_ADMIN.equals(usuario.getRol())) {
            return mapping.findForward("accesoDenegado");
        }

        String accion        = request.getParameter("accion");
        String expedienteId  = request.getParameter("expedienteId");
        String observaciones = request.getParameter("observaciones");

        if (expedienteId == null || expedienteId.trim().length() == 0) {
            ActionMessages errors = new ActionMessages();
            errors.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.expediente.requerido"));
            saveErrors(request, errors);
            return mapping.findForward("formulario");
        }

        try {
            PensionLocalHome home = (PensionLocalHome) ServiceLocator.getInstance()
                    .getLocalHome(Constants.JNDI_PENSION_LOCAL_HOME);
            PensionLocal ejb = home.create();
            Long expId = new Long(expedienteId);

            if ("aprobar".equals(accion)) {
                ejb.aprobarPension(expId, usuario.getLogin(),
                        observaciones != null ? observaciones : "");
                request.setAttribute("mensajeOk", "Pensión aprobada correctamente.");
                log.info("Pension aprobada expedienteId=" + expId
                        + " por " + usuario.getLogin());

            } else if ("denegar".equals(accion)) {
                String motivoDenegacion = request.getParameter("motivoDenegacion");
                ejb.denegarPension(expId, usuario.getLogin(),
                        motivoDenegacion != null ? motivoDenegacion : observaciones);
                request.setAttribute("mensajeOk", "Pensión denegada.");
                log.info("Pension denegada expedienteId=" + expId
                        + " por " + usuario.getLogin());

            } else {
                log.warn("Accion de resolucion desconocida: " + accion);
                return mapping.findForward("formulario");
            }

            return mapping.findForward("exito");

        } catch (PensionException e) {
            log.warn("Error de negocio en resolucion pension expedienteId=" + expedienteId
                    + ": " + e.getMessage());
            ActionMessages msgs = new ActionMessages();
            msgs.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage(e.getCodigoError()));
            saveErrors(request, msgs);
            return mapping.findForward("formulario");

        } catch (Exception e) {
            log.error("Error al resolver pension expedienteId=" + expedienteId, e);
            ActionMessages msgs = new ActionMessages();
            msgs.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.general.sistema"));
            saveErrors(request, msgs);
            return mapping.findForward("error");
        }
    }
}
