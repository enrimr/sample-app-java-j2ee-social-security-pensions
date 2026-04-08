package com.segsocial.giss.auditoria.ejb;

import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import javax.ejb.CreateException;
import com.segsocial.giss.auditoria.dao.AuditoriaDAO;
import com.segsocial.giss.auditoria.model.AuditoriaRegistro;
import org.apache.log4j.Logger;
import java.util.Date;
import java.util.List;

/**
 * EJB Stateless Session Bean para auditoría de operaciones.
 *
 * Este bean usa TransactionAttribute REQUIRES_NEW para garantizar
 * que los registros de auditoría se persisten incluso cuando la
 * transacción del llamador hace rollback. Esto es esencial para
 * mantener trazabilidad de errores y accesos fallidos.
 *
 * Ejemplo: si un funcionario intenta una operación no autorizada y
 * la transacción principal falla, la auditoría del intento se guarda igualmente.
 *
 * JNDI: giss/AuditoriaBean/local
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class AuditoriaBean implements SessionBean {

    private static final Logger log = Logger.getLogger(AuditoriaBean.class);
    private static final Logger auditLog = Logger.getLogger("auditoria");

    private SessionContext ctx;
    private AuditoriaDAO auditoriaDAO;

    // -------------------------------------------------------------------------
    // Lifecycle EJB 2.x
    // -------------------------------------------------------------------------

    public void ejbCreate() throws CreateException {
        auditoriaDAO = new AuditoriaDAO();
        log.debug("AuditoriaBean creado");
    }

    public void ejbRemove() {}
    public void ejbActivate() {}
    public void ejbPassivate() {}

    public void setSessionContext(SessionContext ctx) {
        this.ctx = ctx;
    }

    // -------------------------------------------------------------------------
    // Métodos de negocio
    // -------------------------------------------------------------------------

    /**
     * Registra una operación en el log de auditoría.
     * TransactionAttribute: REQUIRES_NEW
     *
     * @param login       Login del usuario que realiza la acción
     * @param accion      Código de acción (constantes en AuditoriaRegistro)
     * @param nssAfectado NSS del afiliado afectado (puede ser null)
     * @param descripcion Descripción de la operación
     * @param ipOrigen    IP del cliente
     */
    public void registrar(String login, String accion, String nssAfectado,
                          String descripcion, String ipOrigen) {
        AuditoriaRegistro registro = construirRegistro(login, accion, nssAfectado,
                descripcion, ipOrigen);
        persistir(registro);
    }

    /**
     * Registra un intento de acceso al sistema.
     * TransactionAttribute: REQUIRES_NEW
     *
     * @param login    Login intentado
     * @param exitoso  true si el acceso fue exitoso
     * @param ipOrigen IP del cliente
     */
    public void registrarAcceso(String login, boolean exitoso, String ipOrigen) {
        String accion = exitoso ? AuditoriaRegistro.ACCION_LOGIN_OK
                               : AuditoriaRegistro.ACCION_LOGIN_FALLIDO;
        String descripcion = exitoso
                ? "Acceso al sistema exitoso para usuario: " + login
                : "Intento de acceso fallido para usuario: " + login;

        AuditoriaRegistro registro = construirRegistro(login, accion, null,
                descripcion, ipOrigen);
        persistir(registro);
    }

    /**
     * Registra una operación con datos anteriores para auditoría de cambios.
     * TransactionAttribute: REQUIRES_NEW
     *
     * @param login          Login del usuario
     * @param accion         Código de acción
     * @param nssAfectado    NSS afectado
     * @param descripcion    Descripción
     * @param ipOrigen       IP de origen
     * @param datosAnteriores JSON o texto con estado previo del objeto
     */
    public void registrarOperacion(String login, String accion, String nssAfectado,
                                   String descripcion, String ipOrigen,
                                   String datosAnteriores) {
        AuditoriaRegistro registro = construirRegistro(login, accion, nssAfectado,
                descripcion, ipOrigen);
        registro.setDatosAnteriores(datosAnteriores);
        persistir(registro);
    }

    /**
     * Consulta registros de auditoría por rango de fechas.
     *
     * @param fechaDesde Fecha inicial
     * @param fechaHasta Fecha final
     * @return Lista de registros en el rango
     */
    public List consultarPorFechas(Date fechaDesde, Date fechaHasta) {
        return auditoriaDAO.findByFechas(fechaDesde, fechaHasta);
    }

    /**
     * Consulta registros de auditoría de un usuario concreto.
     *
     * @param login Login del usuario
     * @return Lista de registros del usuario
     */
    public List consultarPorLogin(String login) {
        return auditoriaDAO.findByLogin(login);
    }

    /**
     * Consulta registros de auditoría afectando a un NSS concreto.
     *
     * @param nss NSS del afiliado
     * @return Lista de registros
     */
    public List consultarPorNss(String nss) {
        return auditoriaDAO.findByNss(nss);
    }

    /**
     * Consulta registros de un tipo de acción concreto.
     *
     * @param accion Código de acción
     * @return Lista de registros
     */
    public List consultarPorAccion(String accion) {
        return auditoriaDAO.findByAccion(accion);
    }

    // -------------------------------------------------------------------------
    // Métodos privados
    // -------------------------------------------------------------------------

    private AuditoriaRegistro construirRegistro(String login, String accion,
                                                 String nssAfectado, String descripcion,
                                                 String ipOrigen) {
        AuditoriaRegistro registro = new AuditoriaRegistro();
        registro.setLogin(login);
        registro.setAccion(accion);
        registro.setNssAfectado(nssAfectado);
        registro.setDescripcion(descripcion);
        registro.setIpOrigen(ipOrigen);
        registro.setFechaAccion(new Date());
        registro.setFechaCreacion(new Date());
        return registro;
    }

    private void persistir(AuditoriaRegistro registro) {
        try {
            auditoriaDAO.save(registro);
            auditLog.info("[" + registro.getAccion() + "] "
                    + "user=" + registro.getLogin()
                    + " nss=" + registro.getNssAfectado()
                    + " ip=" + registro.getIpOrigen()
                    + " desc=" + registro.getDescripcion());
        } catch (Exception e) {
            // No propagar error de auditoría - solo log
            log.error("Error al persistir registro de auditoria: " + e.getMessage(), e);
        }
    }
}
