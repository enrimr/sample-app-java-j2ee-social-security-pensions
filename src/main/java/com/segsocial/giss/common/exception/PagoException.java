package com.segsocial.giss.common.exception;

/**
 * Excepcion de negocio para operaciones de pago.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PagoException extends GissException {

    private static final long serialVersionUID = 1L;

    public static final String CUENTA_INVALIDA       = "ERR_PAGO_001";
    public static final String IMPORTE_NEGATIVO      = "ERR_PAGO_002";
    public static final String PAGO_DUPLICADO        = "ERR_PAGO_003";
    public static final String ERROR_CICS            = "ERR_PAGO_004";
    public static final String DOMICILIACION_ACTIVA  = "ERR_PAGO_005";

    public PagoException(String codigoError, String mensaje) {
        super(codigoError, mensaje);
    }

    public PagoException(String codigoError, String mensaje, Throwable causa) {
        super(codigoError, mensaje, causa);
    }

    public PagoException(String mensaje) {
        super(mensaje);
    }
}
