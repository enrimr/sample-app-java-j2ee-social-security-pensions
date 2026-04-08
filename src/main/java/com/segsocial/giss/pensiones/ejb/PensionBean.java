package com.segsocial.giss.pensiones.ejb;

import com.segsocial.giss.afiliados.dao.AfiliadoDAO;
import com.segsocial.giss.afiliados.model.Afiliado;
import com.segsocial.giss.common.exception.AfiliadoNoEncontradoException;
import com.segsocial.giss.common.exception.GissException;
import com.segsocial.giss.common.exception.PensionException;
import com.segsocial.giss.common.util.Constants;
import com.segsocial.giss.pensiones.dao.ExpedienteDAO;
import com.segsocial.giss.pensiones.dao.PensionDAO;
import com.segsocial.giss.pensiones.model.Expediente;
import com.segsocial.giss.pensiones.model.Pension;
import org.apache.log4j.Logger;

import javax.ejb.CreateException;
import javax.ejb.EJBException;
import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Session Bean Stateless para la gestion de Pensiones.
 *
 * Gestiona el ciclo de vida completo de las pensiones:
 * solicitud, tramitacion en expediente, calculo, resolucion (aprobacion/denegacion)
 * y suspension.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PensionBean implements SessionBean {

    private static final Logger log = Logger.getLogger(PensionBean.class);

    private SessionContext sessionContext;
    private PensionDAO     pensionDAO;
    private AfiliadoDAO    afiliadoDAO;
    private ExpedienteDAO  expedienteDAO;

    // =========================================================================
    // METODOS DE NEGOCIO
    // =========================================================================

    /**
     * Inicia el proceso de solicitud de una pension.
     * Crea el registro de pension en estado SOLICITADA y abre un expediente.
     *
     * @param pension datos de la solicitud
     * @return ID de la pension creada
     * @throws PensionException si no cumple requisitos
     * @throws AfiliadoNoEncontradoException si NSS no existe
     */
    public Long solicitarPension(Pension pension)
            throws PensionException, AfiliadoNoEncontradoException, GissException {

        log.info("Solicitud de pension - NSS: " + pension.getNss() + " - Tipo: " + pension.getTipoPension());

        // Validar que el afiliado existe y esta en alta
        Afiliado afiliado = afiliadoDAO.buscarPorNss(pension.getNss());

        if (!afiliado.isEnAlta() && !"BAJA_DEFUNCION".equals(afiliado.getEstado())) {
            throw new PensionException(PensionException.AFILIADO_BAJA,
                "El afiliado con NSS " + pension.getNss() + " no esta en alta activa");
        }

        // Verificar que no tenga ya una pension del mismo tipo activa
        List pensionesActivas = pensionDAO.findPorNssYTipo(pension.getNss(), pension.getTipoPension());
        for (int i = 0; i < pensionesActivas.size(); i++) {
            Pension p = (Pension) pensionesActivas.get(i);
            if ("APROBADA".equals(p.getEstado()) || "EN_TRAMITE".equals(p.getEstado())) {
                throw new PensionException(PensionException.PENSION_YA_EXISTENTE,
                    "Ya existe una pension activa del tipo " + pension.getTipoPension() +
                    " para el afiliado " + pension.getNss());
            }
        }

        // Configurar datos iniciales de la pension
        pension.setEstado(Constants.ESTADO_PENSION_SOLICITADA);
        pension.setFechaSolicitud(new Date());
        pension.setUsuarioCreacion(sessionContext.getCallerPrincipal().getName());

        // Guardar la pension
        Long pensionId = (Long) pensionDAO.guardar(pension);
        pension.setId(pensionId);

        // Abrir expediente administrativo
        Expediente expediente = new Expediente();
        expediente.setNss(pension.getNss());
        expediente.setTipo(pension.getTipoPension());
        expediente.setEstado("ABIERTO");
        expediente.setFechaApertura(new Date());
        expediente.setFuncionarioGestor(sessionContext.getCallerPrincipal().getName());
        expediente.setDescripcion("Expediente de solicitud de pension de " + pension.getTipoPension());

        // Generar numero de expediente: YYYY-PP-NNNNNN
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy");
        String anyo = sdf.format(new Date());
        String codigoProvincia = pension.getNss().substring(0, 2);
        expediente.setNumeroExpediente(anyo + "-" + codigoProvincia + "-" + String.format("%06d", pensionId));

        Long expedienteId = (Long) expedienteDAO.guardar(expediente);

        // Actualizar pension con el ID del expediente
        pension.setExpedienteId(expedienteId);
        pensionDAO.actualizar(pension);

        // Cambiar estado a EN_TRAMITE
        pension.setEstado(Constants.ESTADO_PENSION_EN_TRAMITE);
        pensionDAO.actualizar(pension);

        log.info("Solicitud de pension creada. ID: " + pensionId + ", Expediente: " + expediente.getNumeroExpediente());
        return pensionId;
    }

    /**
     * Consulta una pension por su ID.
     */
    public Pension consultarPension(Long id) throws GissException {
        log.debug("Consultando pension ID: " + id);
        Pension pension = (Pension) pensionDAO.buscarPorId(Pension.class, id);
        if (pension == null) {
            throw new GissException("ERR_PENSION_007", "No se encontro pension con ID: " + id);
        }
        return pension;
    }

    /**
     * Aprueba una pension. Solo puede hacerlo un SUPERVISOR o ADMIN.
     *
     * @param id             ID de la pension
     * @param importeAprobado importe mensual aprobado
     * @throws PensionException si el estado no es EN_TRAMITE
     */
    public void aprobarPension(Long id, BigDecimal importeAprobado)
            throws PensionException, GissException {

        log.info("Aprobando pension ID: " + id + " - Importe: " + importeAprobado);

        Pension pension = (Pension) pensionDAO.buscarPorId(Pension.class, id);
        if (pension == null) {
            throw new GissException("ERR_PENSION_007", "No se encontro pension ID: " + id);
        }

        if (!"EN_TRAMITE".equals(pension.getEstado()) && !"SOLICITADA".equals(pension.getEstado())) {
            throw new PensionException(PensionException.ESTADO_INVALIDO,
                "La pension con ID " + id + " no puede aprobarse desde el estado: " + pension.getEstado());
        }

        if (importeAprobado == null || importeAprobado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PensionException("ERR_PENSION_008",
                "El importe aprobado debe ser positivo");
        }

        pension.setEstado(Constants.ESTADO_PENSION_APROBADA);
        pension.setImporteMensual(importeAprobado);
        pension.setFechaResolucion(new Date());
        pension.setFechaInicioPrestacion(new Date());
        pension.setFuncionarioResolutor(sessionContext.getCallerPrincipal().getName());
        pension.setFechaModificacion(new Date());

        pensionDAO.actualizar(pension);

        // Actualizar expediente
        if (pension.getExpedienteId() != null) {
            Expediente expediente = (Expediente) expedienteDAO.buscarPorId(Expediente.class, pension.getExpedienteId());
            if (expediente != null) {
                expediente.setEstado("RESUELTO");
                expediente.setFechaResolucion(new Date());
                expedienteDAO.actualizar(expediente);
            }
        }

        log.info("Pension ID: " + id + " APROBADA con importe: " + importeAprobado);
    }

    /**
     * Deniega una pension.
     *
     * @param id             ID de la pension
     * @param motivoDenegacion razon de la denegacion
     * @throws PensionException si el estado no es correcto
     */
    public void denegarPension(Long id, String motivoDenegacion)
            throws PensionException, GissException {

        log.info("Denegando pension ID: " + id);

        Pension pension = (Pension) pensionDAO.buscarPorId(Pension.class, id);
        if (pension == null) {
            throw new GissException("ERR_PENSION_007", "No se encontro pension ID: " + id);
        }

        if (!"EN_TRAMITE".equals(pension.getEstado()) && !"SOLICITADA".equals(pension.getEstado())) {
            throw new PensionException(PensionException.ESTADO_INVALIDO,
                "La pension no puede denegarse desde el estado: " + pension.getEstado());
        }

        pension.setEstado(Constants.ESTADO_PENSION_DENEGADA);
        pension.setMotivoDenegacion(motivoDenegacion);
        pension.setFechaResolucion(new Date());
        pension.setFuncionarioResolutor(sessionContext.getCallerPrincipal().getName());
        pension.setFechaModificacion(new Date());

        pensionDAO.actualizar(pension);

        log.info("Pension ID: " + id + " DENEGADA. Motivo: " + motivoDenegacion);
    }

    /**
     * Suspende temporalmente una pension activa.
     */
    public void suspenderPension(Long id) throws PensionException, GissException {
        log.info("Suspendiendo pension ID: " + id);

        Pension pension = (Pension) pensionDAO.buscarPorId(Pension.class, id);
        if (pension == null) {
            throw new GissException("ERR_PENSION_007", "No se encontro pension ID: " + id);
        }

        if (!"APROBADA".equals(pension.getEstado())) {
            throw new PensionException(PensionException.ESTADO_INVALIDO,
                "Solo se puede suspender una pension en estado APROBADA. Estado actual: " + pension.getEstado());
        }

        pension.setEstado(Constants.ESTADO_PENSION_SUSPENDIDA);
        pension.setFechaSuspension(new Date());
        pension.setFechaModificacion(new Date());

        pensionDAO.actualizar(pension);
        log.info("Pension ID: " + id + " SUSPENDIDA");
    }

    /**
     * Lista todas las pensiones de un afiliado por NSS.
     */
    public List listarPorNss(String nss) {
        log.debug("Listando pensiones para NSS: " + nss);
        return pensionDAO.findPorNss(nss);
    }

    /**
     * Lista pensiones por estado (para gestion de backoffice).
     */
    public List listarPorEstado(String estado, int pagina) {
        int offset = (pagina - 1) * Constants.TAMANO_PAGINA;
        return pensionDAO.findPorEstado(estado, offset, Constants.TAMANO_PAGINA);
    }

    // =========================================================================
    // METODOS DEL CICLO DE VIDA EJB
    // =========================================================================

    public void ejbCreate() throws CreateException {
        log.debug("PensionBean.ejbCreate()");
        pensionDAO    = new PensionDAO();
        afiliadoDAO   = new AfiliadoDAO();
        expedienteDAO = new ExpedienteDAO();
    }

    public void ejbRemove() throws EJBException {}

    public void ejbActivate() throws EJBException {}

    public void ejbPassivate() throws EJBException {}

    public void setSessionContext(SessionContext ctx) throws EJBException {
        this.sessionContext = ctx;
    }
}
