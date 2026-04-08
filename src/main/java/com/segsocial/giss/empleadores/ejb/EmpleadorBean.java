package com.segsocial.giss.empleadores.ejb;

import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import javax.ejb.CreateException;
import com.segsocial.giss.empleadores.dao.EmpleadorDAO;
import com.segsocial.giss.empleadores.model.Empleador;
import org.apache.log4j.Logger;
import java.util.Date;
import java.util.List;

/**
 * EJB Stateless Session Bean para la gestión de empleadores.
 * Mantiene el registro de empresas afiliadas que cotizan por sus trabajadores.
 *
 * JNDI: giss/EmpleadorBean/local
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class EmpleadorBean implements SessionBean {

    private static final Logger log = Logger.getLogger(EmpleadorBean.class);

    private SessionContext ctx;
    private EmpleadorDAO empleadorDAO;

    // -------------------------------------------------------------------------
    // Lifecycle EJB 2.x
    // -------------------------------------------------------------------------

    public void ejbCreate() throws CreateException {
        empleadorDAO = new EmpleadorDAO();
        log.debug("EmpleadorBean creado");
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
     * Registra un nuevo empleador en el sistema.
     * El CCC (Código Cuenta Cotización) debe ser único.
     *
     * CCC Formato: PP-RRRR-NNNNNNNNNN-CC (provincia-régimen-número-control)
     *
     * @param empleador Datos del empleador
     */
    public void altaEmpleador(Empleador empleador) {
        log.info("Dando de alta empleador CCC=" + empleador.getCcc()
                + " NIF=" + empleador.getNif());

        // Verificar CCC único
        if (empleadorDAO.findByCcc(empleador.getCcc()) != null) {
            throw new IllegalStateException("Ya existe un empleador con CCC=" + empleador.getCcc());
        }

        empleador.setEstado("ACTIVO");
        empleador.setFechaAlta(new Date());
        empleador.setFechaCreacion(new Date());
        empleadorDAO.save(empleador);
        log.info("Empleador dado de alta: CCC=" + empleador.getCcc());
    }

    /**
     * Actualiza los datos de un empleador existente.
     *
     * @param empleador Empleador con datos actualizados
     */
    public void modificarEmpleador(Empleador empleador) {
        log.info("Modificando empleador CCC=" + empleador.getCcc());
        empleador.setFechaModificacion(new Date());
        empleadorDAO.update(empleador);
    }

    /**
     * Da de baja a un empleador.
     * Implica que ya no cotizará activamente por sus trabajadores.
     *
     * @param ccc          Código Cuenta de Cotización
     * @param motivo       Motivo de la baja
     * @param usuarioLogin Usuario que realiza la operación
     */
    public void bajaEmpleador(String ccc, String motivo, String usuarioLogin) {
        log.info("Dando de baja empleador CCC=" + ccc + " usuario=" + usuarioLogin);
        Empleador emp = empleadorDAO.findByCcc(ccc);
        if (emp != null) {
            emp.setEstado("BAJA");
            emp.setFechaBaja(new Date());
            emp.setMotivoBaja(motivo);
            emp.setFechaModificacion(new Date());
            emp.setUsuarioModificacion(usuarioLogin);
            empleadorDAO.update(emp);
        } else {
            log.warn("Empleador no encontrado para baja: CCC=" + ccc);
        }
    }

    /**
     * Busca un empleador por su Código Cuenta de Cotización.
     *
     * @param ccc Código Cuenta de Cotización
     * @return Empleador encontrado o null
     */
    public Empleador buscarPorCcc(String ccc) {
        return empleadorDAO.findByCcc(ccc);
    }

    /**
     * Busca un empleador por su NIF/CIF.
     *
     * @param nif NIF o CIF del empleador
     * @return Empleador encontrado o null
     */
    public Empleador buscarPorNif(String nif) {
        return empleadorDAO.findByNif(nif);
    }

    /**
     * Busca empleadores por razón social (búsqueda parcial).
     *
     * @param razonSocial Nombre o parte del nombre a buscar
     * @return Lista de empleadores que coinciden
     */
    public List buscarPorRazonSocial(String razonSocial) {
        log.debug("Buscando empleadores razonSocial LIKE '%" + razonSocial + "%'");
        return empleadorDAO.findByRazonSocial(razonSocial);
    }

    /**
     * Devuelve todos los empleadores activos.
     *
     * @return Lista completa de empleadores activos
     */
    public List obtenerTodos() {
        return empleadorDAO.findAll();
    }
}
