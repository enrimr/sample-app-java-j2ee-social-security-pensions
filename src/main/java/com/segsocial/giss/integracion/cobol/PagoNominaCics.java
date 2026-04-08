package com.segsocial.giss.integracion.cobol;

import org.apache.log4j.Logger;

import java.math.BigDecimal;

/**
 * Implementa la transaccion CICS PNOM (Pago Nomina de Pensiones).
 *
 * COPYBOOK COBOL de entrada (DFHCOMMAREA - 100 bytes):
 * <pre>
 *   01 WS-ENTRADA-PNOM.
 *      05 WS-NSS          PIC X(12).
 *      05 WS-IBAN         PIC X(24).
 *      05 WS-IMPORTE      PIC 9(13)V99.    <- 15 bytes sin punto decimal
 *      05 WS-PERIODO      PIC X(6).        <- YYYYMM
 *      05 WS-TIPO-PAGO    PIC X(2).        <- NM=Nomina, EX=Extraordinaria, DV=Devolucion
 *      05 FILLER          PIC X(41).
 * </pre>
 *
 * COPYBOOK COBOL de salida (100 bytes):
 * <pre>
 *   01 WS-SALIDA-PNOM.
 *      05 WS-RC           PIC X(4).        <- 0000=OK, 0001=Cuenta invalida, 0002=Error banco
 *      05 WS-REF-CONFIRM  PIC X(20).       <- Referencia de confirmacion del banco
 *      05 WS-ESTADO-BANCO PIC X(2).        <- OK, KO
 *      05 WS-FECHA-PROC   PIC X(8).        <- YYYYMMDD
 *      05 FILLER          PIC X(66).
 * </pre>
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class PagoNominaCics {

    private static final Logger log = Logger.getLogger(PagoNominaCics.class);

    private static final String CODIGO_TRANSACCION = "PNOM";
    private static final int    LONGITUD_ENTRADA   = 100;
    private static final int    LONGITUD_SALIDA    = 100;

    private CicsClient cicsClient;

    public PagoNominaCics() {
        this.cicsClient = new CicsClient();
    }

    public PagoNominaCics(CicsClient client) {
        this.cicsClient = client;
    }

    /**
     * Ejecuta el pago de nomina a traves del CICS.
     *
     * @param nss        NSS del pensionista
     * @param iban       IBAN de destino (formato ES + 22 digitos)
     * @param importe    importe neto a abonar (despues de IRPF)
     * @param periodo    periodo de nomina en formato YYYYMM
     * @return referencia de confirmacion del banco (20 caracteres)
     * @throws CicsException si hay error en la transaccion
     */
    public String ejecutarPago(String nss, String iban, BigDecimal importe, String periodo)
            throws CicsException {

        log.info("Ejecutando transaccion PNOM - NSS: " + nss + " - IBAN: " + mascararIban(iban) +
                 " - Importe: " + importe + " - Periodo: " + periodo);

        // Construir registro de entrada COBOL (100 bytes)
        String registroEntrada = construirRegistroEntrada(nss, iban, importe, periodo);

        if (registroEntrada.length() != LONGITUD_ENTRADA) {
            throw new CicsException("9999",
                "Error interno: registro de entrada PNOM invalido. Longitud: " +
                registroEntrada.length() + " (esperado: " + LONGITUD_ENTRADA + ")");
        }

        // Llamar al CICS
        String respuesta = cicsClient.ejecutarTransaccion(CODIGO_TRANSACCION, registroEntrada);

        // Parsear respuesta
        return parsearRespuesta(respuesta, nss, periodo);
    }

    /**
     * Construye el registro de entrada COBOL para la transaccion PNOM.
     * Total: 100 bytes de longitud fija.
     */
    private String construirRegistroEntrada(String nss, String iban, BigDecimal importe, String periodo) {
        StringBuffer sb = new StringBuffer();

        // WS-NSS: 12 bytes
        sb.append(CicsClient.padDerecha(nss != null ? nss : "", 12));

        // WS-IBAN: 24 bytes (IBAN sin espacios, alineado a la izquierda)
        String ibanLimpio = iban != null ? iban.replaceAll("\\s+", "") : "";
        sb.append(CicsClient.padDerecha(ibanLimpio, 24));

        // WS-IMPORTE: 15 bytes (PIC 9(13)V99 - sin punto decimal, 2 decimales implicitos)
        String importeStr = importe.multiply(new BigDecimal("100"))
                                   .toBigInteger().toString();
        sb.append(CicsClient.padIzquierda(importeStr, 15));

        // WS-PERIODO: 6 bytes (YYYYMM)
        String periodoLimpio = periodo != null ? periodo.replaceAll("-", "").substring(0, 6) : "000000";
        sb.append(CicsClient.padDerecha(periodoLimpio, 6));

        // WS-TIPO-PAGO: 2 bytes
        sb.append("NM");

        // FILLER: 41 bytes
        sb.append(CicsClient.padDerecha("", 41));

        return sb.toString();
    }

    /**
     * Parsea la respuesta COBOL del CICS y extrae la referencia de confirmacion.
     */
    private String parsearRespuesta(String respuesta, String nss, String periodo) throws CicsException {
        if (respuesta == null || respuesta.length() < 30) {
            throw new CicsException(CicsClient.CICS_RC_ERROR_COMM,
                "Respuesta CICS invalida o truncada para PNOM. Longitud: " +
                (respuesta != null ? respuesta.length() : "null"));
        }

        // Parsear segun COPYBOOK
        String codigoRetorno   = respuesta.substring(0, 4).trim();
        String refConfirmacion = respuesta.substring(4, 24).trim();
        String estadoBanco     = respuesta.substring(24, 26).trim();
        String fechaProceso    = respuesta.substring(26, 34).trim();

        log.debug("Respuesta PNOM - RC: " + codigoRetorno + " - Ref: " + refConfirmacion +
                  " - Estado: " + estadoBanco + " - Fecha: " + fechaProceso);

        if (!CicsClient.CICS_RC_OK.equals(codigoRetorno)) {
            String mensajeError = "Error en transaccion PNOM. RC: " + codigoRetorno +
                                  " - NSS: " + nss + " - Periodo: " + periodo;
            log.error(mensajeError);
            throw new CicsException(codigoRetorno, mensajeError);
        }

        if ("KO".equals(estadoBanco)) {
            throw new CicsException("0002",
                "El banco rechazo la transferencia para NSS: " + nss +
                ". Estado banco: " + estadoBanco);
        }

        log.info("Transaccion PNOM completada correctamente. Ref: " + refConfirmacion);
        return refConfirmacion;
    }

    /**
     * Enmascara el IBAN para logs (muestra solo los primeros 4 y ultimos 4 digitos).
     */
    private String mascararIban(String iban) {
        if (iban == null || iban.length() < 8) return "****";
        return iban.substring(0, 4) + "****" + iban.substring(iban.length() - 4);
    }
}
