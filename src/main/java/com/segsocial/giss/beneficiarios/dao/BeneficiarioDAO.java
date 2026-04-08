package com.segsocial.giss.beneficiarios.dao;

import com.segsocial.giss.common.dao.BaseDAO;
import com.segsocial.giss.beneficiarios.model.Beneficiario;
import org.apache.log4j.Logger;
import java.util.List;

/**
 * DAO para la entidad Beneficiario.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class BeneficiarioDAO extends BaseDAO {

    private static final Logger log = Logger.getLogger(BeneficiarioDAO.class);

    public void save(Beneficiario beneficiario) {
        getSession().save(beneficiario);
    }

    public void update(Beneficiario beneficiario) {
        getSession().update(beneficiario);
    }

    public Beneficiario findById(Long id) {
        return (Beneficiario) getSession().get(Beneficiario.class, id);
    }

    /**
     * Obtiene los beneficiarios derivados de un asegurado (causante).
     *
     * @param nssAsegurado NSS del causante
     * @return Lista de beneficiarios activos
     */
    public List findByNssAsegurado(String nssAsegurado) {
        String hql = "FROM Beneficiario b WHERE b.nssAsegurado = :nss "
                + "AND b.estado = 'ACTIVO' ORDER BY b.tipoVinculo";
        return ejecutarConsulta(hql, new Object[]{"nss", nssAsegurado});
    }

    /**
     * Obtiene beneficiarios asociados a una pensión.
     *
     * @param pensionId ID de la pensión
     * @return Lista de beneficiarios
     */
    public List findByPensionId(Long pensionId) {
        String hql = "FROM Beneficiario b WHERE b.pensionId = :pensionId "
                + "AND b.estado = 'ACTIVO'";
        return ejecutarConsulta(hql, new Object[]{"pensionId", pensionId});
    }

    /**
     * Busca un beneficiario por su NIF.
     *
     * @param nif NIF del beneficiario
     * @return Beneficiario encontrado o null
     */
    public Beneficiario findByNif(String nif) {
        String hql = "FROM Beneficiario b WHERE UPPER(b.nif) = UPPER(:nif)";
        List resultados = ejecutarConsulta(hql, new Object[]{"nif", nif});
        return resultados.isEmpty() ? null : (Beneficiario) resultados.get(0);
    }
}
