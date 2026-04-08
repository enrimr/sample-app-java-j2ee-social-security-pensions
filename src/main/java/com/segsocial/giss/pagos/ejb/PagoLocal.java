package com.segsocial.giss.pagos.ejb;

import javax.ejb.EJBLocalObject;
import com.segsocial.giss.pagos.model.Pago;
import com.segsocial.giss.common.exception.PagoException;
import java.util.List;

/**
 * Interfaz local del EJB de gestión de pagos.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface PagoLocal extends EJBLocalObject {

    Pago procesarPago(Long pensionId, String periodoNomina, String usuarioLogin)
            throws PagoException;

    void anularPago(Long pagoId, String motivo, String usuarioLogin)
            throws PagoException;

    Pago buscarPagoPorId(Long pagoId) throws PagoException;

    List buscarPagosPorAfiliado(String nss);

    List buscarPagosPorPension(Long pensionId);

    List buscarPagosPendientes();

    List buscarPagosParaConciliacion(String periodoNomina);
}
