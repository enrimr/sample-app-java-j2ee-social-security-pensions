package com.segsocial.giss.pagos.action;

import com.segsocial.giss.pagos.ejb.PagoLocal;
import com.segsocial.giss.pagos.ejb.PagoLocalHome;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.ServiceLocator;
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
import java.util.List;

/**
 * Action de Struts para la consulta del historial de pagos de un afiliado.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class ConsultaPagoAction extends Action {

    private static final Logger log = Logger.getLogger(ConsultaPagoAction.class);

    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(Constants.SESION_USUARIO) == null) {
            return mapping.findForward("login");
        }

        String nss = request.getParameter("nss");
        if (nss == null || nss.trim().length() == 0) {
            return mapping.findForward("formulario");
        }

        try {
            PagoLocalHome home = (PagoLocalHome) ServiceLocator.getInstance()
                    .getLocalHome(Constants.JNDI_PAGO_LOCAL_HOME);
            PagoLocal ejb = home.create();

            List pagos = ejb.buscarPagosPorAfiliado(nss.trim());

            request.setAttribute("listaPagos", pagos);
            request.setAttribute("nssConsultado", nss);
            request.setAttribute("totalPagos", new Integer(pagos.size()));

            log.debug("Consulta pagos NSS=" + nss + " total=" + pagos.size());

            return mapping.findForward("listaPagos");

        } catch (Exception e) {
            log.error("Error al consultar pagos NSS=" + nss, e);
            ActionMessages msgs = new ActionMessages();
            msgs.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.general.sistema"));
            saveErrors(request, msgs);
            return mapping.findForward("error");
        }
    }
}
