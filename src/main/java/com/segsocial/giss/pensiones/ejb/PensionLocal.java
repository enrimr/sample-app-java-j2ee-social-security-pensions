package com.segsocial.giss.pensiones.ejb;

import javax.ejb.EJBLocalObject;
import com.segsocial.giss.pensiones.model.Pension;
import com.segsocial.giss.pensiones.model.Expediente;
import com.segsocial.giss.common.exception.PensionException;
import com.segsocial.giss.common.exception.AfiliadoNoEncontradoException;
import java.util.List;

/**
 * Interfaz local del EJB de gestión de pensiones.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface PensionLocal extends EJBLocalObject {

    Expediente solicitarPension(String nss, String tipoPension, String motivoSolicitud,
                                 String gradoIncapacidad, String nssCausante,
                                 String usuarioLogin)
            throws PensionException, AfiliadoNoEncontradoException;

    void aprobarPension(Long expedienteId, String usuarioResolutor, String observaciones)
            throws PensionException;

    void denegarPension(Long expedienteId, String usuarioResolutor, String motivoDenegacion)
            throws PensionException;

    void suspenderPension(Long pensionId, String motivo, String usuarioLogin)
            throws PensionException;

    void reactivarPension(Long pensionId, String usuarioLogin)
            throws PensionException;

    Pension buscarPensionPorId(Long pensionId) throws PensionException;

    List buscarPensionesAfiliado(String nss);

    List buscarPensionesEnTramite();

    List buscarPensionesAprobadas();
}
