package com.segsocial.giss.integracion.cobol;

import org.apache.log4j.Logger;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Implementa la transaccion CICS CSLD (Consulta de Saldo acumulado de pensiones).
 *
 * COPYBOOK COBOL de entrada (CSLD - 50 bytes):
 * <pre>
 *   01 WS-ENTRADA-CSLD.
 *      05 WS-NSS          PIC X(12).
 *      05 WS-ANYO         PIC X(4).
 *      05 FILLER          PIC X(34).
 * </pre>
 *
 * COPYBOOK COBOL de salida (100 bytes):
 * <pre>
 *   01 WS-SALIDA-CSLD.
 *      05 WS-RC                PIC X(4).
 *      05 WS-NSS               PIC X(12).
 *      05 WS-SALDO-ANYO        PIC 9(13)V99.   <- Importe total pagado en el anyo
 *      05 WS-SALDO-HISTORICO   PIC 9(13)V99.   <- Importe total historico
 *      05 WS-NUM-PAGOS         PIC 9(5).        <- Numero de pagos realizados
 *      05 WS-FECHA-ULTIMO      PIC X(8).        <- Fecha ultimo pago YYYYMMDD
 *      05 WS-IMPORTE-ULTIMO    PIC 9(10)V99.   <- Importe ultimo pago
 *      05 FILLER               PIC X(16).
 * </pre>
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class ConsultaSaldoCics {

    private static final Logger log = Logger.getLogger(ConsultaSaldoCics.class);

    private static final String CODIGO_TRANSACCION = "CSLD";

    private CicsClient cicsClient;

    public ConsultaSaldoCics() {
        this.cicsClient = new CicsClient();
    }

    /**
     * Resultado de la consulta de saldo CICS.
     */
    public static class ResultadoConsultaSaldo {
        private String     nss;
        private BigDecimal saldoAnyo;
        private BigDecimal saldoHistorico;
        private int        numeroPagos;
        private Date       fechaUltimoPago;
        private BigDecimal importeUltimoPago;

        public String getNss() { return nss; }
        public void setNss(String nss) { this.nss = nss; }
        public BigDecimal getSaldoAnyo() { return saldoAnyo; }
        public void setSaldoAnyo(BigDecimal saldoAnyo) { this.saldoAnyo = saldoAnyo; }
        public BigDecimal getSaldoHistorico() { return saldoHistorico; }
        public void setSaldoHistorico(BigDecimal saldoHistorico) { this.saldoHistorico = saldoHistorico; }
        public int getNumeroPagos() { return numeroPagos; }
        public void setNumeroPagos(int numeroPagos) { this.numeroPagos = numeroPagos; }
        public Date getFechaUltimoPago() { return fechaUltimoPago; }
        public void setFechaUltimoPago(Date fechaUltimoPago) { this.fechaUltimoPago = fechaUltimoPago; }
        public BigDecimal getImporteUltimoPago() { return importeUltimoPago; }
        public void setImporteUltimoPago(BigDecimal importeUltimoPago) { this.importeUltimoPago = importeUltimoPago; }
    }

    /**
     * Consulta el saldo acumulado de pagos para un NSS en el CICS.
     *
     * @param nss  NSS del afiliado
     * @param anyo anyo de consulta (YYYY)
     * @return resultado con saldos y datos del ultimo pago
     * @throws CicsException si hay error en la transaccion
     */
    public ResultadoConsultaSaldo consultarSaldo(String nss, int anyo) throws CicsException {
        log.info("Consultando saldo CICS para NSS: " + nss + " - Anyo: " + anyo);

        // Construir registro de entrada (50 bytes)
        StringBuffer entrada = new StringBuffer();
        entrada.append(CicsClient.padDerecha(nss != null ? nss : "", 12));
        entrada.append(CicsClient.padDerecha(String.valueOf(anyo), 4));
        entrada.append(CicsClient.padDerecha("", 34));

        String respuesta = cicsClient.ejecutarTransaccion(CODIGO_TRANSACCION, entrada.toString());

        return parsearRespuesta(respuesta, nss);
    }

    private ResultadoConsultaSaldo parsearRespuesta(String respuesta, String nss) throws CicsException {
        if (respuesta == null || respuesta.length() < 54) {
            throw new CicsException(CicsClient.CICS_RC_ERROR_COMM,
                "Respuesta CSLD invalida. Longitud: " + (respuesta != null ? respuesta.length() : "null"));
        }

        String codigoRetorno = respuesta.substring(0, 4).trim();
        if (!CicsClient.CICS_RC_OK.equals(codigoRetorno)) {
            throw new CicsException(codigoRetorno, "Error CICS CSLD. RC: " + codigoRetorno + " NSS: " + nss);
        }

        ResultadoConsultaSaldo resultado = new ResultadoConsultaSaldo();
        resultado.setNss(respuesta.substring(4, 16).trim());

        // Importes almacenados sin punto decimal (2 decimales implicitos)
        String saldoAnyoStr    = respuesta.substring(16, 31).trim();
        String saldoHistStr    = respuesta.substring(31, 46).trim();
        String numPagosStr     = respuesta.substring(46, 51).trim();
        String fechaUltimoStr  = respuesta.substring(51, 59).trim();
        String impUltimoStr    = respuesta.substring(59, 71).trim();

        try {
            resultado.setSaldoAnyo(parsearImporteCobol(saldoAnyoStr));
            resultado.setSaldoHistorico(parsearImporteCobol(saldoHistStr));
            resultado.setNumeroPagos(Integer.parseInt(numPagosStr.isEmpty() ? "0" : numPagosStr));
            resultado.setImporteUltimoPago(parsearImporteCobol(impUltimoStr));

            if (fechaUltimoStr.length() == 8 && !fechaUltimoStr.trim().equals("00000000")) {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
                resultado.setFechaUltimoPago(sdf.parse(fechaUltimoStr));
            }
        } catch (Exception e) {
            log.warn("Error al parsear respuesta CSLD: " + e.getMessage());
        }

        log.debug("Saldo CICS - NSS: " + nss + " - Saldo anyo: " + resultado.getSaldoAnyo() +
                  " - Historico: " + resultado.getSaldoHistorico());
        return resultado;
    }

    private BigDecimal parsearImporteCobol(String valorCobol) {
        if (valorCobol == null || valorCobol.trim().isEmpty()) return BigDecimal.ZERO;
        try {
            // Valor COBOL: PIC 9(13)V99 -> dividir por 100 para obtener euros
            long valorLong = Long.parseLong(valorCobol.trim());
            return new BigDecimal(valorLong).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
