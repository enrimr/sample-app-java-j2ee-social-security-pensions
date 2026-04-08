package com.segsocial.giss.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilidades para manejo de importes monetarios en euros.
 * Utiliza BigDecimal para precision en calculos financieros.
 * Locale espanol para formateo.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public final class ImporteUtil {

    private ImporteUtil() {
    }

    public static final int DECIMALES_EUROS = 2;
    public static final Locale LOCALE_ES    = new Locale("es", "ES");

    /**
     * Redondea un BigDecimal a 2 decimales usando HALF_UP (redondeo estandar bancario).
     */
    public static BigDecimal redondear(BigDecimal importe) {
        if (importe == null) return BigDecimal.ZERO;
        return importe.setScale(DECIMALES_EUROS, RoundingMode.HALF_UP);
    }

    /**
     * Formatea un BigDecimal como importe en euros (ej: 1.234,56 EUR).
     */
    public static String formatearEuros(BigDecimal importe) {
        if (importe == null) return "0,00 EUR";
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_ES);
        return nf.format(importe);
    }

    /**
     * Formatea como numero con 2 decimales sin simbolo de moneda.
     */
    public static String formatearImporte(BigDecimal importe) {
        if (importe == null) return "0,00";
        NumberFormat nf = NumberFormat.getNumberInstance(LOCALE_ES);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(importe);
    }

    /**
     * Convierte un String con formato espanol (ej: "1.234,56") a BigDecimal.
     */
    public static BigDecimal parsearImporte(String importeStr) {
        if (importeStr == null || importeStr.trim().length() == 0) return BigDecimal.ZERO;

        // Convertir formato espanol a formato Java: quitar puntos de miles, cambiar coma por punto
        String normalizado = importeStr.trim()
                .replaceAll("\\.", "")
                .replaceAll(",", ".");

        try {
            return new BigDecimal(normalizado).setScale(DECIMALES_EUROS, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * Aplica un porcentaje a un importe base.
     * Ejemplo: aplicarPorcentaje(1000, 0.52) = 520.00
     */
    public static BigDecimal aplicarPorcentaje(BigDecimal base, double porcentaje) {
        if (base == null) return BigDecimal.ZERO;
        BigDecimal factor = new BigDecimal(String.valueOf(porcentaje));
        return redondear(base.multiply(factor));
    }

    /**
     * Aplica un incremento porcentual (ej: IPC 2%).
     * Ejemplo: aplicarIncremento(1000, 0.02) = 1020.00
     */
    public static BigDecimal aplicarIncremento(BigDecimal base, double porcentajeIncremento) {
        if (base == null) return BigDecimal.ZERO;
        BigDecimal factor = BigDecimal.ONE.add(new BigDecimal(String.valueOf(porcentajeIncremento)));
        return redondear(base.multiply(factor));
    }

    /**
     * Suma una lista de importes.
     */
    public static BigDecimal sumar(BigDecimal[] importes) {
        BigDecimal total = BigDecimal.ZERO;
        if (importes == null) return total;
        for (int i = 0; i < importes.length; i++) {
            if (importes[i] != null) {
                total = total.add(importes[i]);
            }
        }
        return redondear(total);
    }

    /**
     * Verifica que un importe es positivo (mayor que cero).
     */
    public static boolean esPositivo(BigDecimal importe) {
        return importe != null && importe.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Verifica que un importe no es negativo.
     */
    public static boolean esNoNegativo(BigDecimal importe) {
        return importe != null && importe.compareTo(BigDecimal.ZERO) >= 0;
    }
}
