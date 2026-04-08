package com.segsocial.giss.integracion.cobol;

import org.apache.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Properties;

/**
 * Cliente de integracion con el sistema CICS (Customer Information Control System) de IBM.
 *
 * Simula la comunicacion con el mainframe IBM z/OS mediante transacciones CICS.
 * En el entorno real, se utilizaria IBM CICS Transaction Gateway (CTG) con
 * el adaptador de recursos JCA. En este mock, se simula la comunicacion TCP/IP
 * directa con registros de longitud fija en formato EBCDIC.
 *
 * PROTOCOLO SIMULADO:
 * - Cada transaccion CICS se identifica con un codigo de 4 caracteres (ej: PNOM, CSLD)
 * - Los registros tienen longitud fija (layout COBOL COPYBOOK)
 * - Codificacion IBM Code Page 1047 (EBCDIC)
 * - Timeout: 5 segundos por transaccion
 *
 * NOTA: Esta implementacion es un MOCK para desarrollo y pruebas.
 *       La logica real requeriria IBM CTG Client SDK.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 * @see PagoNominaCics
 * @see ConsultaSaldoCics
 * @see HistorialCotizacionesCics
 */
public class CicsClient {

    private static final Logger log = Logger.getLogger(CicsClient.class);

    // Configuracion cargada desde cics.properties
    private String  cicsHost;
    private int     cicsPort;
    private int     timeoutMs;
    private boolean mockMode;
    private String  cicsEncoding;

    // Codigo de retorno CICS: 0 = OK, otros = error
    public static final String CICS_RC_OK           = "0000";
    public static final String CICS_RC_NSS_NOEXISTE = "0001";
    public static final String CICS_RC_SALDO_INSUF  = "0002";
    public static final String CICS_RC_TIMEOUT      = "0099";
    public static final String CICS_RC_ERROR_COMM   = "0098";
    public static final String CICS_RC_TRANSACT_ERR = "0097";

    public CicsClient() {
        cargarConfiguracion();
    }

    /**
     * Carga la configuracion del cliente CICS desde el archivo cics.properties.
     */
    private void cargarConfiguracion() {
        Properties props = new Properties();
        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream("cics.properties");
            if (is != null) {
                props.load(is);
                is.close();
            }
        } catch (IOException e) {
            log.warn("No se pudo cargar cics.properties, usando valores por defecto", e);
        }

        cicsHost     = props.getProperty("cics.host",     "localhost");
        cicsPort     = Integer.parseInt(props.getProperty("cics.port",    "2006"));
        timeoutMs    = Integer.parseInt(props.getProperty("cics.timeout", "5000"));
        mockMode     = Boolean.parseBoolean(props.getProperty("cics.mock", "true"));
        cicsEncoding = props.getProperty("cics.encoding", "CP1047");

        log.info("CicsClient configurado - host: " + cicsHost + ":" + cicsPort +
                 " - mock: " + mockMode + " - encoding: " + cicsEncoding);
    }

    /**
     * Ejecuta una transaccion CICS y devuelve el registro de respuesta.
     *
     * En modo mock, devuelve datos ficticios predefinidos segun la transaccion.
     * En modo real, establece conexion TCP con el CICS y envia el registro.
     *
     * @param codigoTransaccion codigo de 4 caracteres de la transaccion CICS
     * @param registroEntrada   datos de entrada en formato COBOL (longitud fija)
     * @return registro de respuesta del CICS (longitud fija)
     * @throws CicsException si hay error de comunicacion o la transaccion falla
     */
    public String ejecutarTransaccion(String codigoTransaccion, String registroEntrada)
            throws CicsException {

        log.info("Ejecutando transaccion CICS: " + codigoTransaccion);
        log.debug("Registro de entrada (" + registroEntrada.length() + " bytes): [" + registroEntrada + "]");

        if (mockMode) {
            return ejecutarTransaccionMock(codigoTransaccion, registroEntrada);
        } else {
            return ejecutarTransaccionReal(codigoTransaccion, registroEntrada);
        }
    }

    /**
     * Modo MOCK: simula respuestas del CICS sin conexion real al mainframe.
     * Las respuestas son ficticias pero tienen el formato correcto del COPYBOOK COBOL.
     */
    private String ejecutarTransaccionMock(String codigoTx, String entrada) throws CicsException {
        log.debug("Modo MOCK - simulando respuesta CICS para transaccion: " + codigoTx);

        // Simular latencia de red al mainframe (50-200ms)
        try {
            Thread.sleep(50 + (long)(Math.random() * 150));
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }

        // Simular ocasionalmente un 2% de fallos
        if (Math.random() < 0.02) {
            log.warn("Simulando error CICS ocasional para transaccion: " + codigoTx);
            throw new CicsException(CICS_RC_ERROR_COMM, "Error simulado de comunicacion con CICS");
        }

        StringBuffer respuesta = new StringBuffer();

        if (Constants.CICS_TX_PAGO_NOMINA.equals(codigoTx)) {
            // PNOM - Respuesta de pago: RC(4) + REF_CONFIRMACION(20) + ESTADO(2) + FECHA(8)
            String refConfirmacion = "PNOM" + System.currentTimeMillis();
            refConfirmacion = refConfirmacion.substring(0, Math.min(refConfirmacion.length(), 20));
            // Pad derecha hasta 20
            while (refConfirmacion.length() < 20) refConfirmacion += " ";

            respuesta.append(CICS_RC_OK);           // 4  - Codigo retorno
            respuesta.append(refConfirmacion);       // 20 - Referencia confirmacion
            respuesta.append("OK");                  // 2  - Estado banco
            respuesta.append(obtenerFechaHoy());     // 8  - Fecha proceso YYYYMMDD
            respuesta.append(padDerecha("", 66));    // 66 - Relleno hasta 100 bytes totales

        } else if (Constants.CICS_TX_CONSULTA_SALDO.equals(codigoTx)) {
            // CSLD - Respuesta: RC(4) + NSS(12) + SALDO_ACUMULADO(15) + ULTIMO_PAGO_FECHA(8)
            String nss = entrada.substring(0, Math.min(12, entrada.length()));
            String saldo = formatearNumerico("125432.50", 15, 2);

            respuesta.append(CICS_RC_OK);            // 4
            respuesta.append(padDerecha(nss, 12));   // 12
            respuesta.append(saldo);                 // 15
            respuesta.append(obtenerFechaHoy());     // 8
            respuesta.append(padDerecha("", 61));    // relleno

        } else if (Constants.CICS_TX_HISTORIAL_COTIZACIONES.equals(codigoTx)) {
            // HCOT - Respuesta: RC(4) + NUM_REGISTROS(3) + registros(50 cada uno)
            respuesta.append(CICS_RC_OK);            // 4
            respuesta.append("003");                 // 3 - numero de registros mock
            // 3 registros de cotizacion ficticios de 50 bytes cada uno
            respuesta.append(generarRegistroCotizacionMock("01", "200601", "200612", "1200.00"));
            respuesta.append(generarRegistroCotizacionMock("02", "200701", "200712", "1350.00"));
            respuesta.append(generarRegistroCotizacionMock("03", "200801", "200808", "1500.00"));

        } else if (Constants.CICS_TX_ALTA_AFILIADO.equals(codigoTx)) {
            // AAFL - Respuesta: RC(4) + NSS_ASIGNADO(12) + ESTADO(2) + FILLER(82)
            String nssAsignado = "28029876543" + (System.currentTimeMillis() % 10);
            respuesta.append(CICS_RC_OK);
            respuesta.append(padDerecha(nssAsignado, 12));
            respuesta.append("OK");
            respuesta.append(padDerecha("", 82));

        } else {
            log.warn("Transaccion CICS no reconocida en mock: " + codigoTx);
            throw new CicsException(CICS_RC_TRANSACT_ERR,
                "Transaccion CICS no soportada: " + codigoTx);
        }

        String respuestaStr = respuesta.toString();
        log.debug("Respuesta CICS mock (" + respuestaStr.length() + " bytes): [" + respuestaStr + "]");
        return respuestaStr;
    }

    /**
     * Modo REAL: conexion TCP directa al CICS (no implementado en entorno de desarrollo).
     * En produccion usaria IBM CTG (CICS Transaction Gateway) JCA adapter.
     */
    private String ejecutarTransaccionReal(String codigoTx, String entrada) throws CicsException {
        Socket socket = null;
        try {
            log.debug("Conectando a CICS: " + cicsHost + ":" + cicsPort);
            socket = new Socket(cicsHost, cicsPort);
            socket.setSoTimeout(timeoutMs);

            OutputStream out = socket.getOutputStream();
            InputStream  in  = socket.getInputStream();

            // Cabecera: longitud(4) + codigo_tx(4) + datos
            String payload = String.format("%04d", entrada.length() + 8) + codigoTx + entrada;
            byte[] payloadBytes = payload.getBytes(cicsEncoding);

            out.write(payloadBytes);
            out.flush();

            log.debug("Enviados " + payloadBytes.length + " bytes al CICS");

            // Leer respuesta (primer campo: longitud en 4 bytes)
            byte[] longitudBytes = new byte[4];
            int leidos = in.read(longitudBytes);
            if (leidos < 4) {
                throw new CicsException(CICS_RC_ERROR_COMM, "Respuesta incompleta del CICS");
            }

            int longitudRespuesta = Integer.parseInt(new String(longitudBytes, cicsEncoding).trim());
            byte[] respuestaBytes = new byte[longitudRespuesta];
            leidos = 0;
            while (leidos < longitudRespuesta) {
                int n = in.read(respuestaBytes, leidos, longitudRespuesta - leidos);
                if (n < 0) break;
                leidos += n;
            }

            String respuesta = new String(respuestaBytes, cicsEncoding);
            log.debug("Respuesta CICS real recibida: " + leidos + " bytes");
            return respuesta;

        } catch (SocketTimeoutException e) {
            log.error("Timeout en transaccion CICS: " + codigoTx, e);
            throw new CicsException(CICS_RC_TIMEOUT,
                "Timeout en transaccion CICS " + codigoTx + " (>" + timeoutMs + "ms)");
        } catch (IOException e) {
            log.error("Error de I/O en transaccion CICS: " + codigoTx, e);
            throw new CicsException(CICS_RC_ERROR_COMM,
                "Error de comunicacion con CICS: " + e.getMessage(), e);
        } finally {
            if (socket != null) {
                try { socket.close(); } catch (IOException e) { /* ignorar */ }
            }
        }
    }

    // =========================================================================
    // METODOS DE UTILIDAD PARA FORMATO COBOL
    // =========================================================================

    /** Rellena con espacios a la derecha hasta la longitud indicada. */
    public static String padDerecha(String valor, int longitud) {
        if (valor == null) valor = "";
        StringBuffer sb = new StringBuffer(valor);
        while (sb.length() < longitud) sb.append(' ');
        if (sb.length() > longitud) return sb.substring(0, longitud);
        return sb.toString();
    }

    /** Rellena con ceros a la izquierda hasta la longitud indicada. */
    public static String padIzquierda(String valor, int longitud) {
        if (valor == null) valor = "";
        StringBuffer sb = new StringBuffer(valor);
        while (sb.length() < longitud) sb.insert(0, '0');
        if (sb.length() > longitud) return sb.substring(sb.length() - longitud);
        return sb.toString();
    }

    /** Formatea un numero con decimales en formato COBOL (sin punto decimal). */
    public static String formatearNumerico(String valor, int longitud, int decimales) {
        if (valor == null) valor = "0";
        String sinPunto = valor.replaceAll("\\.", "");
        return padIzquierda(sinPunto, longitud);
    }

    private String obtenerFechaHoy() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
        return sdf.format(new java.util.Date());
    }

    private String generarRegistroCotizacionMock(String seq, String periodoDesde, String periodoHasta, String base) {
        StringBuffer reg = new StringBuffer();
        reg.append(padIzquierda(seq, 2));                   // 2  - Numero secuencial
        reg.append(padDerecha(periodoDesde, 6));             // 6  - Periodo desde YYYYMM
        reg.append(padDerecha(periodoHasta, 6));             // 6  - Periodo hasta YYYYMM
        reg.append(formatearNumerico(base, 12, 2));          // 12 - Base cotizacion
        reg.append(padDerecha("GENERAL", 10));               // 10 - Regimen
        reg.append(padDerecha("28", 2));                     // 2  - Provincia
        reg.append(padDerecha("", 12));                      // 12 - Relleno
        return reg.toString(); // Total: 50 bytes
    }

    public boolean isMockMode() { return mockMode; }
    public String getCicsHost() { return cicsHost; }

    // Importar Constants aqui para evitar dependencia circular en el inner mock
    private static class Constants {
        static final String CICS_TX_PAGO_NOMINA            = "PNOM";
        static final String CICS_TX_CONSULTA_SALDO         = "CSLD";
        static final String CICS_TX_HISTORIAL_COTIZACIONES = "HCOT";
        static final String CICS_TX_ALTA_AFILIADO          = "AAFL";
    }
}
