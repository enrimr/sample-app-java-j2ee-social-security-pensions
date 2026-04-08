package com.segsocial.giss.beneficiarios.ejb;

import javax.ejb.EJBLocalObject;
import com.segsocial.giss.beneficiarios.model.Beneficiario;
import java.util.List;

/**
 * Interfaz local del EJB de gestión de beneficiarios.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface BeneficiarioLocal extends EJBLocalObject {

    Beneficiario altaBeneficiario(Beneficiario beneficiario);

    void modificarBeneficiario(Beneficiario beneficiario);

    void bajaBeneficiario(Long beneficiarioId, String motivo, String usuarioLogin);

    Beneficiario buscarPorId(Long id);

    List buscarPorNssAsegurado(String nssAsegurado);

    List buscarBeneficiariosPension(Long pensionId);
}
