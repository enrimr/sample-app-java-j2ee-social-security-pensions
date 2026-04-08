package com.segsocial.giss.integracion.cobol;

import org.apache.log4j.Logger;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementa la transaccion CICS HCOT (Historial de Cotizaciones del mainframe).
 *
 * Obtiene el resumen de cotizaciones anuales almacenado en los ficheros VSAM
 * del mainframe IBM. Esta informacion es la fuente de verdad historica de las
 * cotizaciones anteriores a la migracion al sistema GISS.
 *
 * COPYBOOK COBOL entrada (HCOT - 50 bytes):
 * <pre>
 *   01 WS-ENTRADA-HCOT.
 *      05 WS-NSS        PIC X(12).
 *      05 WS-ANYO-DESDE PIC X(4).
 *      05 WS-ANYO-HASTA PIC X(4).
 *      05 FILLER        PIC X(30).
 * </pre>
 *
 * Cada registro de cotizacion en respuesta (50 bytes):
 * <pre>
 *   01 WS-REG-COTIZACION.
 *      05 WS-SEQ        PIC X(2).
 *      05 WS-PERIODO-D  PIC X(6).   YYYYMM
 *      05 WS-PERIODO-H  PIC X(6).   YYYYMM
 *      05 WS-BASE-CC    PIC 9(10)V99.
 *      05 WS-REGIMEN    PIC X(10).
 *      05 WS-PROVINCIA  PIC X(2).
 *      05 FILLER        PIC X(12).
 * </pre>
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public class HistorialCotizacionesCics {

    private static final Logger log = Logger.getLogger(HistorialCotizacionesCics.class);

    private static final String CODIGO_TRANSACCION       = "HCOT";
    private static final int    BYTES_POR_REGISTRO       = 50;

    private CicsClient cicsClient;

    public HistorialCotizacionesCics() {
        this.cicsClient = new CicsClient();
    }

    /**
     * Registro de cotizacion obtenido del CICS.
     */
    public static class RegistroCotizacionCics {
        private String     periodoDesde;    // YYYYMM
        private String     periodoHasta;    // YYYYMM
        private BigDecimal baseCC;          // Base Contingencias Comunes
        private String     regimen;
        private String     codigoProvincia;

        public String getPeriodoDesde() { return periodoDesde; }
        public void setPeriodoDesde(String pd) { this.periodoDesde = pd; }
        public String getPeriodoHasta() { return periodoHasta; }
        public void setPeriodoHasta(String ph) { this.periodoHasta = ph; }
        public BigDecimal getBaseCC() { return baseCC; }
        public void setBaseCC(BigDecimal bc) { this.baseCC = bc; }
        public String getRegimen() { return regimen; }
        public void setRegimen(String r) { this.regimen = r; }
        public String getCodigoProvincia() { return codigoProvincia; }
        public void setCodigoProvincia(String cp) { this.codigoProvincia = cp; }

        public String toString() {
            return "RegistroCotizacionCics{periodo=" + periodoDesde + "-" + periodoHasta +
                   ", baseCC=" + baseCC + ", regimen=" + regimen + "}";
        }
    }

    /**
     * Obtiene el historial de cotizaciones del VSAM del mainframe para un rango de anyos.
     *
     * @param nss       NSS del afiliado
     * @param anyoDesde primer anyo de la consulta
     * @param anyoHasta ultimo anyo de la consulta
     * @return lista de registros de cotizacion
     * @throws CicsException si hay error en la transaccion
     */
    public List obtenerHistorial(String nss, int anyoDesde, int anyoHasta) throws CicsException {
        log.info("Consultando historial cotizaciones CICS - NSS: " + nss +
                 " - Anyos: " + anyoDesde + " a " + anyoHasta);

        // Construir entrada (50 bytes)
        StringBuffer entrada = new StringBuffer();
        entrada.append(CicsClient.padDerecha(nss != null ? nss : "", 12));
        entrada.append(CicsClient.padIzquierda(String.valueOf(anyoDesde), 4));
        entrada.append(CicsClient.padIzquierda(String.valueOf(anyoHasta), 4));
        entrada.append(CicsClient.padDerecha("", 30));

        String respuesta = cicsClient.ejecutarTransaccion(CODIGO_TRANSACCION, entrada.toString());

        return parsearRespuesta(respuesta, nss);
    }

    private List parsearRespuesta(String respuesta, String nss) throws CicsException {
        List registros = new ArrayList();

        if (respuesta == null || respuesta.length() < 7) {
            throw new CicsException(CicsClient.CICS_RC_ERROR_COMM,
                "Respuesta HCOT invalida para NSS: " + nss);
        }

        String codigoRetorno = respuesta.substring(0, 4).trim();
        if (!CicsClient.CICS_RC_OK.equals(codigoRetorno)) {
            throw new CicsException(codigoRetorno, "Error CICS HCOT RC=" + codigoRetorno + " NSS=" + nss);
        }

        int numRegistros = 0;
        try {
            numRegistros = Integer.parseInt(respuesta.substring(4, 7).trim());
        } catch (NumberFormatException e) {
            log.warn("No se pudo parsear numero de registros HCOT: " + respuesta.substring(4, 7));
            return registros;
        }

        log.debug("HCOT: " + numRegistros + " registros para NSS: " + nss);

        int offset = 7;
        for (int i = 0; i < numRegistros; i++) {
            if (offset + BYTES_POR_REGISTRO > respuesta.length()) {
                log.warn("Respuesta HCOT truncada en registro " + i + " de " + numRegistros);
                break;
            }

            String registro = respuesta.substring(offset, offset + BYTES_POR_REGISTRO);
            RegistroCotizacionCics reg = parsearRegistro(registro);
            if (reg != null) {
                registros.add(reg);
                log.debug("Registro CICS: " + reg.toString());
            }
            offset += BYTES_POR_REGISTRO;
        }

        log.info("Historial CICS obtenido: " + registros.size() + " registros para NSS: " + nss);
        return registros;
    }

    private RegistroCotizacionCics parsearRegistro(String registro) {
        try {
            RegistroCotizacionCics reg = new RegistroCotizacionCics();
            // Layout: SEQ(2) + PD(6) + PH(6) + BASE_CC(12) + REGIMEN(10) + PROV(2) + FILL(12)
            reg.setPeriodoDesde(registro.substring(2, 8).trim());
            reg.setPeriodoHasta(registro.substring(8, 14).trim());

            String baseCCStr = registro.substring(14, 26).trim();
            if (!baseCCStr.isEmpty()) {
                long baseLong = Long.parseLong(baseCCStr);
                reg.setBaseCC(new BigDecimal(baseLong).divide(new BigDecimal("100"),
                    2, java.math.RoundingMode.HALF_UP));
            } else {
                reg.setBaseCC(BigDecimal.ZERO);
            }

            reg.setRegimen(registro.substring(26, 36).trim());
            reg.setCodigoProvincia(registro.substring(36, 38).trim());

            return reg;
        } catch (Exception e) {
            log.warn("Error al parsear registro HCOT: " + e.getMessage());
            return null;
        }
    }
}
