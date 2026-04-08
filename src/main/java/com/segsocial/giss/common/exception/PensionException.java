package com.segsocial.giss.common.exception;

/**
 * Excepcion de negocio para operaciones de pension.
 * Se lanza cuando se violan reglas de negocio como periodos insuficientes,
 * edad minima no alcanzada, pension ya existente, etc.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PensionException extends GissException {

    private static final long serialVersionUID = 1L;

    public static final String PERIODOS_INSUFICIENTES    = "ERR_PENSION_001";
    public static final String EDAD_INSUFICIENTE         = "ERR_PENSION_002";
    public static final String PENSION_YA_EXISTENTE      = "ERR_PENSION_003";
    public static final String ESTADO_INVALIDO           = "ERR_PENSION_004";
    public static final String CALCULO_FALLIDO           = "ERR_PENSION_005";
    public static final String AFILIADO_BAJA             = "ERR_PENSION_006";

    public PensionException(String codigoError, String mensaje) {
        super(codigoError, mensaje);
    }

    public PensionException(String codigoError, String mensaje, Throwable causa) {
        super(codigoError, mensaje, causa);
    }

    public PensionException(String mensaje) {
        super(mensaje);
    }
}
