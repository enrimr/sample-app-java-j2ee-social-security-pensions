package com.segsocial.giss.cotizaciones.ejb;

import javax.ejb.EJBLocalObject;
import com.segsocial.giss.cotizaciones.model.Cotizacion;
import java.util.List;
import java.math.BigDecimal;

/**
 * Interfaz local del EJB de gestión de cotizaciones.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface CotizacionLocal extends EJBLocalObject {

    void registrarCotizacion(Cotizacion cotizacion);

    List obtenerHistorialAfiliado(String nss);

    int contarMesesCotizados(String nss);

    BigDecimal sumarBasesUltimos180Meses(String nss);

    List obtenerCotizacionesPorEmpleador(String ccc);

    List obtenerCotizacionesPorPeriodo(String periodoDesde, String periodoHasta);
}
