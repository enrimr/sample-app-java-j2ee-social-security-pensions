package com.segsocial.giss.integracion.cobol;

/**
 * Excepcion lanzada por errores en la comunicacion o ejecucion de transacciones CICS.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class CicsException extends Exception {

    private static final long serialVersionUID = 1L;

    private String codigoRetornoCics;

    public CicsException(String codigoRetorno, String mensaje) {
        super(mensaje);
        this.codigoRetornoCics = codigoRetorno;
    }

    public CicsException(String codigoRetorno, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigoRetornoCics = codigoRetorno;
    }

    public String getCodigoRetornoCics() {
        return codigoRetornoCics;
    }

    public boolean isTimeout() {
        return CicsClient.CICS_RC_TIMEOUT.equals(codigoRetornoCics);
    }

    public boolean isErrorComunicacion() {
        return CicsClient.CICS_RC_ERROR_COMM.equals(codigoRetornoCics);
    }
}
