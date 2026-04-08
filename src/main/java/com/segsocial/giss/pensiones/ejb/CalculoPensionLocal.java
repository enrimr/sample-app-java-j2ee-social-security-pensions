package com.segsocial.giss.pensiones.ejb;

import javax.ejb.EJBLocalObject;
import com.segsocial.giss.common.exception.PensionException;
import java.math.BigDecimal;

/**
 * Interfaz local del EJB de cálculo de pensiones.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public interface CalculoPensionLocal extends EJBLocalObject {

    BigDecimal calcularJubilacion(String nss) throws PensionException;

    BigDecimal calcularInvalidez(String nss, int gradoIncapacidad) throws PensionException;

    BigDecimal calcularViudedad(String nssCausante) throws PensionException;

    BigDecimal calcularOrfandad(String nssCausante, int numHijos) throws PensionException;

    BigDecimal calcularBaseReguladora(String nss) throws PensionException;
}
