package com.segsocial.giss.common.exception;

/**
 * Excepcion lanzada cuando no se encuentra un afiliado por NSS o NIF.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class AfiliadoNoEncontradoException extends GissException {

    private static final long serialVersionUID = 1L;

    private String identificador;

    public AfiliadoNoEncontradoException(String nss) {
        super("ERR_AFILIADO_001", "No se encontro ningun afiliado con identificador: " + nss);
        this.identificador = nss;
    }

    public AfiliadoNoEncontradoException(String codigoError, String nss) {
        super(codigoError, "No se encontro ningun afiliado con identificador: " + nss);
        this.identificador = nss;
    }

    public String getIdentificador() {
        return identificador;
    }
}
