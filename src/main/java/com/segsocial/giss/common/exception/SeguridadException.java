package com.segsocial.giss.common.exception;

/**
 * Excepcion para errores de autenticacion y autorizacion.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class SeguridadException extends GissException {

    private static final long serialVersionUID = 1L;

    public static final String CREDENCIALES_INVALIDAS  = "ERR_SEG_001";
    public static final String ACCESO_DENEGADO         = "ERR_SEG_002";
    public static final String SESION_EXPIRADA         = "ERR_SEG_003";
    public static final String CUENTA_BLOQUEADA        = "ERR_SEG_004";
    public static final String USUARIO_NO_ACTIVO       = "ERR_SEG_005";

    public SeguridadException(String codigoError, String mensaje) {
        super(codigoError, mensaje);
    }

    public SeguridadException(String mensaje) {
        super(mensaje);
    }
}
