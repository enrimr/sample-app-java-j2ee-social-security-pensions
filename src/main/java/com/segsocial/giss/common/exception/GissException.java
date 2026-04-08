package com.segsocial.giss.common.exception;

/**
 * Excepcion base comprobada para la aplicacion GISS.
 * Todas las excepciones de negocio heredan de esta clase.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class GissException extends Exception {

    private static final long serialVersionUID = 1L;

    private String codigoError;
    private Object[] parametros;

    public GissException(String mensaje) {
        super(mensaje);
    }

    public GissException(String codigoError, String mensaje) {
        super(mensaje);
        this.codigoError = codigoError;
    }

    public GissException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public GissException(String codigoError, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigoError = codigoError;
    }

    public GissException(String codigoError, String mensaje, Object[] parametros) {
        super(mensaje);
        this.codigoError = codigoError;
        this.parametros = parametros;
    }

    public String getCodigoError() {
        return codigoError;
    }

    public void setCodigoError(String codigoError) {
        this.codigoError = codigoError;
    }

    public Object[] getParametros() {
        return parametros;
    }

    public void setParametros(Object[] parametros) {
        this.parametros = parametros;
    }
}
