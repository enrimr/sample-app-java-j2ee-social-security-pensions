package com.segsocial.giss.pensiones.action;

import com.segsocial.giss.pensiones.ejb.PensionLocal;
import com.segsocial.giss.pensiones.ejb.PensionLocalHome;
import com.segsocial.giss.pensiones.ejb.CalculoPensionLocal;
import com.segsocial.giss.pensiones.ejb.CalculoPensionLocalHome;
import com.segsocial.giss.pensiones.model.Expediente;
import com.segsocial.giss.pensiones.form.PensionForm;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.common.util.ServiceLocator;
import com.segsocial.giss.common.exception.PensionException;
import com.segsocial.giss.common.exception.AfiliadoNoEncontradoException;
import com.segsocial.giss.seguridad.model.Usuario;
import org.apache.log4j.Logger;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.ActionMessages;
import org.apache.struts.action.ActionMessage;
import org.apache.struts.action.ActionErrors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.math.BigDecimal;

/**
 * Action de Struts para presentar una solicitud de pensión.
 * Soporta dos modos: calcular el importe estimado o presentar la solicitud definitiva.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class SolicitarPensionAction extends Action {

    private static final Logger log = Logger.getLogger(SolicitarPensionAction.class);

    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(Constants.SESION_USUARIO) == null) {
            return mapping.findForward("login");
        }

        Usuario usuario = (Usuario) session.getAttribute(Constants.SESION_USUARIO);
        PensionForm pensionForm = (PensionForm) form;

        // Validar el formulario
        ActionErrors errors = pensionForm.validate(mapping, request);
        if (errors != null && !errors.isEmpty()) {
            saveErrors(request, errors);
            return mapping.findForward("formulario");
        }

        String accion = pensionForm.getAccion();

        try {
            if ("calcular".equals(accion)) {
                // Solo calcula el importe estimado sin crear expediente
                return calcularImporte(pensionForm, request, mapping);
            } else {
                // Presenta la solicitud definitiva
                return presentarSolicitud(pensionForm, request, mapping, usuario);
            }

        } catch (PensionException e) {
            log.warn("Error de negocio al solicitar pension NSS="
                    + pensionForm.getNss() + ": " + e.getMessage());
            ActionMessages msgs = new ActionMessages();
            msgs.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage(e.getCodigoError()));
            saveErrors(request, msgs);
            return mapping.findForward("formulario");

        } catch (AfiliadoNoEncontradoException e) {
            ActionMessages msgs = new ActionMessages();
            msgs.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.afiliado.no.encontrado", pensionForm.getNss()));
            saveErrors(request, msgs);
            return mapping.findForward("formulario");

        } catch (Exception e) {
            log.error("Error inesperado al solicitar pension NSS=" + pensionForm.getNss(), e);
            ActionMessages msgs = new ActionMessages();
            msgs.add(ActionMessages.GLOBAL_MESSAGE,
                    new ActionMessage("error.general.sistema"));
            saveErrors(request, msgs);
            return mapping.findForward("error");
        }
    }

    private ActionForward calcularImporte(PensionForm form, HttpServletRequest request,
                                           ActionMapping mapping)
            throws Exception {

        CalculoPensionLocalHome calcHome =
                (CalculoPensionLocalHome) ServiceLocator.getInstance()
                .getLocalHome(Constants.JNDI_CALCULO_PENSION_LOCAL_HOME);
        CalculoPensionLocal calcEjb = calcHome.create();

        BigDecimal importeEstimado = null;

        String tipo = form.getTipoPension();
        if (Constants.TIPO_PENSION_JUBILACION.equals(tipo)) {
            importeEstimado = calcEjb.calcularJubilacion(form.getNss());
        } else if (Constants.TIPO_PENSION_INVALIDEZ.equals(tipo)) {
            int grado = 0;
            if (form.getGradoIncapacidad() != null && form.getGradoIncapacidad().length() > 0) {
                grado = Integer.parseInt(form.getGradoIncapacidad());
            }
            importeEstimado = calcEjb.calcularInvalidez(form.getNss(), grado);
        } else if (Constants.TIPO_PENSION_VIUDEDAD.equals(tipo)) {
            importeEstimado = calcEjb.calcularViudedad(form.getNssCausante());
        } else if (Constants.TIPO_PENSION_ORFANDAD.equals(tipo)) {
            importeEstimado = calcEjb.calcularOrfandad(form.getNssCausante(), 1);
        }

        request.setAttribute("importeEstimado", importeEstimado);
        return mapping.findForward("formulario");
    }

    private ActionForward presentarSolicitud(PensionForm form, HttpServletRequest request,
                                              ActionMapping mapping, Usuario usuario)
            throws Exception {

        PensionLocalHome home = (PensionLocalHome) ServiceLocator.getInstance()
                .getLocalHome(Constants.JNDI_PENSION_LOCAL_HOME);
        PensionLocal ejb = home.create();

        Expediente expediente = ejb.solicitarPension(
                form.getNss(),
                form.getTipoPension(),
                form.getMotivoSolicitud(),
                form.getGradoIncapacidad(),
                form.getNssCausante(),
                usuario.getLogin()
        );

        request.setAttribute("expediente", expediente);
        request.setAttribute("mensajeOk",
                "Solicitud presentada con número de expediente: "
                + expediente.getNumeroExpediente());

        log.info("Pension solicitada NSS=" + form.getNss()
                + " tipo=" + form.getTipoPension()
                + " expediente=" + expediente.getNumeroExpediente()
                + " usuario=" + usuario.getLogin());

        return mapping.findForward("exito");
    }
}
