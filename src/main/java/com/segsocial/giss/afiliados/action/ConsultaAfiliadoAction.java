package com.segsocial.giss.afiliados.action;

import com.segsocial.giss.afiliados.ejb.AfiliadoLocal;
import com.segsocial.giss.afiliados.ejb.AfiliadoLocalHome;
import com.segsocial.giss.afiliados.model.Afiliado;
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
 * Action de Struts para consulta de afiliados.
 * Permite buscar por NSS, NIF o nombre/apellidos.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class ConsultaAfiliadoAction extends Action {

    private static final Logger log = Logger.getLogger(ConsultaAfiliadoAction.class);

    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(Constants.SESION_USUARIO) == null) {
            return mapping.findForward("login");
        }

        Usuario usuario = (Usuario) session.getAttribute(Constants.SESION_USUARIO);

        String criterioBusqueda = request.getParameter("criterio");
        String valorBusqueda    = request.getParameter("valor");

        if (valorBusqueda == null || valorBusqueda.trim().length() == 0) {
            return mapping.findForward("formulario");
        }

        try {
            AfiliadoLocalHome home = (AfiliadoLocalHome) ServiceLocator.getInstance()
                    .getLocalHome(Constants.JNDI_AFILIADO_LOCAL_HOME);
            AfiliadoLocal ejb = home.create();

            if ("nss".equals(criterioBusqueda)) {
                Afiliado afiliado = ejb.buscarPorNss(valorBusqueda.trim());
                if (afiliado != null) {
                    request.setAttribute("afiliado", afiliado);
                    return mapping.findForward("detalleAfiliado");
                } else {
                    ActionMessages errors = new ActionMessages();
                    errors.add(ActionMessages.GLOBAL_MESSAGE,
                            new ActionMessage("error.afiliado.no.encontrado", valorBusqueda));
                    saveErrors(request, errors);
                    return mapping.findForward("formulario");
                }

            } else if ("nif".equals(criterioBusqueda)) {
                Afiliado afiliado = ejb.buscarPorNif(valorBusqueda.trim().toUpperCase());
                if (afiliado != null) {
                    request.setAttribute("afiliado", afiliado);
                    return mapping.findForward("detalleAfiliado");
                } else {
                    ActionMessages errors = new ActionMessages();
                    errors.add(ActionMessages.GLOBAL_MESSAGE,
                            new ActionMessage("error.afiliado.no.encontrado", valorBusqueda));
                    saveErrors(request, errors);
                    return mapping.findForward("formulario");
                }

            } else if ("municipio".equals(criterioBusqueda)) {
                List afiliados = ejb.buscarPorMunicipio(valorBusqueda.trim());
                request.setAttribute("listaAfiliados", afiliados);
                request.setAttribute("totalResultados", new Integer(afiliados.size()));
                return mapping.findForward("listaAfiliados");

            } else {
                // Criterio no reconocido
                return mapping.findForward("formulario");
            }

        } catch (Exception e) {
            log.error("Error en consulta de afiliado criterio=" + criterioBusqueda
                    + " valor=" + valorBusqueda, e);
            ActionMessages errors = new ActionMessages();
            errors.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.general.sistema"));
            saveErrors(request, errors);
            return mapping.findForward("error");
        }
    }
}
