package com.segsocial.giss.beneficiarios.ejb;

import javax.ejb.SessionBean;
import javax.ejb.SessionContext;
import javax.ejb.CreateException;
import com.segsocial.giss.beneficiarios.dao.BeneficiarioDAO;
import com.segsocial.giss.beneficiarios.model.Beneficiario;
import org.apache.log4j.Logger;
import java.util.Date;
import java.util.List;

/**
 * EJB Stateless Session Bean para la gestión de beneficiarios.
 * Los beneficiarios son personas que reciben una pensión derivada
 * (viudedad u orfandad) del asegurado principal (causante).
 *
 * JNDI: giss/BeneficiarioBean/local
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class BeneficiarioBean implements SessionBean {

    private static final Logger log = Logger.getLogger(BeneficiarioBean.class);

    private SessionContext ctx;
    private BeneficiarioDAO beneficiarioDAO;

    // -------------------------------------------------------------------------
    // Lifecycle EJB 2.x
    // -------------------------------------------------------------------------

    public void ejbCreate() throws CreateException {
        beneficiarioDAO = new BeneficiarioDAO();
        log.debug("BeneficiarioBean creado");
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
     * Registra un nuevo beneficiario en el sistema.
     *
     * @param beneficiario Datos del beneficiario
     * @return Beneficiario persistido con ID generado
     */
    public Beneficiario altaBeneficiario(Beneficiario beneficiario) {
        log.info("Dando de alta beneficiario NIF=" + beneficiario.getNif()
                + " nssAsegurado=" + beneficiario.getNssAsegurado());
        beneficiario.setEstado("ACTIVO");
        beneficiario.setFechaAlta(new Date());
        beneficiario.setFechaCreacion(new Date());
        beneficiarioDAO.save(beneficiario);
        log.info("Beneficiario dado de alta con id=" + beneficiario.getId());
        return beneficiario;
    }

    /**
     * Modifica los datos de un beneficiario existente.
     *
     * @param beneficiario Beneficiario con datos actualizados
     */
    public void modificarBeneficiario(Beneficiario beneficiario) {
        log.info("Modificando beneficiario id=" + beneficiario.getId());
        beneficiario.setFechaModificacion(new Date());
        beneficiarioDAO.update(beneficiario);
    }

    /**
     * Da de baja a un beneficiario.
     *
     * @param beneficiarioId ID del beneficiario
     * @param motivo         Motivo de la baja
     * @param usuarioLogin   Login del usuario que realiza la operación
     */
    public void bajaBeneficiario(Long beneficiarioId, String motivo, String usuarioLogin) {
        log.info("Dando de baja beneficiario id=" + beneficiarioId
                + " motivo=" + motivo + " usuario=" + usuarioLogin);
        Beneficiario bene = beneficiarioDAO.findById(beneficiarioId);
        if (bene != null) {
            bene.setEstado("BAJA");
            bene.setFechaBaja(new Date());
            bene.setMotivoBaja(motivo);
            bene.setFechaModificacion(new Date());
            bene.setUsuarioModificacion(usuarioLogin);
            beneficiarioDAO.update(bene);
        }
    }

    /**
     * Busca un beneficiario por su identificador.
     *
     * @param id Identificador del beneficiario
     * @return Beneficiario encontrado o null
     */
    public Beneficiario buscarPorId(Long id) {
        return beneficiarioDAO.findById(id);
    }

    /**
     * Obtiene los beneficiarios derivados de un asegurado (causante).
     *
     * @param nssAsegurado NSS del asegurado del que deriva la pensión
     * @return Lista de beneficiarios
     */
    public List buscarPorNssAsegurado(String nssAsegurado) {
        log.debug("Buscando beneficiarios de NSS=" + nssAsegurado);
        return beneficiarioDAO.findByNssAsegurado(nssAsegurado);
    }

    /**
     * Obtiene los beneficiarios asociados a una pensión.
     *
     * @param pensionId ID de la pensión
     * @return Lista de beneficiarios
     */
    public List buscarBeneficiariosPension(Long pensionId) {
        log.debug("Buscando beneficiarios de pension id=" + pensionId);
        return beneficiarioDAO.findByPensionId(pensionId);
    }
}
