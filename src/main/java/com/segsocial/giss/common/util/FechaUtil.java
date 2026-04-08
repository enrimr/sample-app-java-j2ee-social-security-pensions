package com.segsocial.giss.common.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Utilidades para manejo de fechas en la aplicacion GISS.
 * Incluye calculos de edad, periodos de cotizacion y formateo.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public final class FechaUtil {

    private FechaUtil() {
    }

    /**
     * Calcula la edad en anyos completos a partir de la fecha de nacimiento.
     *
     * @param fechaNacimiento fecha de nacimiento
     * @return edad en anyos completos
     */
    public static int calcularEdad(Date fechaNacimiento) {
        if (fechaNacimiento == null) return 0;

        Calendar nacimiento = Calendar.getInstance();
        nacimiento.setTime(fechaNacimiento);

        Calendar hoy = Calendar.getInstance();

        int edad = hoy.get(Calendar.YEAR) - nacimiento.get(Calendar.YEAR);

        // Ajustar si aun no ha llegado el cumpleanos este anyo
        if (hoy.get(Calendar.DAY_OF_YEAR) < nacimiento.get(Calendar.DAY_OF_YEAR)) {
            edad--;
        }

        return edad;
    }

    /**
     * Calcula el numero de meses entre dos fechas.
     *
     * @param fechaInicio fecha de inicio del periodo
     * @param fechaFin    fecha de fin del periodo
     * @return numero de meses (puede ser negativo si fin < inicio)
     */
    public static int calcularMesesEntreFechas(Date fechaInicio, Date fechaFin) {
        if (fechaInicio == null || fechaFin == null) return 0;

        Calendar inicio = Calendar.getInstance();
        inicio.setTime(fechaInicio);

        Calendar fin = Calendar.getInstance();
        fin.setTime(fechaFin);

        int anyos = fin.get(Calendar.YEAR) - inicio.get(Calendar.YEAR);
        int meses = fin.get(Calendar.MONTH) - inicio.get(Calendar.MONTH);

        return anyos * 12 + meses;
    }

    /**
     * Calcula el numero de anyos entre dos fechas (truncado).
     */
    public static int calcularAnyosEntreFechas(Date fechaInicio, Date fechaFin) {
        return calcularMesesEntreFechas(fechaInicio, fechaFin) / 12;
    }

    /**
     * Verifica si dos periodos (inicio1-fin1 y inicio2-fin2) se solapan.
     */
    public static boolean seSolapan(Date inicio1, Date fin1, Date inicio2, Date fin2) {
        if (inicio1 == null || fin1 == null || inicio2 == null || fin2 == null) return false;
        return inicio1.before(fin2) && fin1.after(inicio2);
    }

    /**
     * Convierte un String en formato dd/MM/yyyy a Date.
     */
    public static Date parseFecha(String fechaStr) throws ParseException {
        if (fechaStr == null || fechaStr.trim().length() == 0) return null;
        SimpleDateFormat sdf = new SimpleDateFormat(Constants.FORMATO_FECHA_PANTALLA);
        sdf.setLenient(false);
        return sdf.parse(fechaStr.trim());
    }

    /**
     * Formatea una Date en formato dd/MM/yyyy.
     */
    public static String formatearFecha(Date fecha) {
        if (fecha == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(Constants.FORMATO_FECHA_PANTALLA);
        return sdf.format(fecha);
    }

    /**
     * Formatea una Date en formato yyyy-MM (periodo de nomina).
     */
    public static String formatearPeriodo(Date fecha) {
        if (fecha == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(Constants.FORMATO_PERIODO);
        return sdf.format(fecha);
    }

    /**
     * Obtiene el primer dia del mes de una fecha dada.
     */
    public static Date getPrimerDiaMes(Date fecha) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(fecha);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * Obtiene el ultimo dia del mes de una fecha dada.
     */
    public static Date getUltimoDiaMes(Date fecha) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(fecha);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }

    /**
     * Verifica si una fecha esta dentro de un rango [inicio, fin].
     */
    public static boolean estaEnRango(Date fecha, Date inicio, Date fin) {
        if (fecha == null) return false;
        boolean despuesInicio = (inicio == null) || !fecha.before(inicio);
        boolean antesDesFin   = (fin == null)    || !fecha.after(fin);
        return despuesInicio && antesDesFin;
    }

    /**
     * Convierte un periodo "yyyy-MM" a Date (primer dia del mes).
     */
    public static Date parsePeriodo(String periodo) throws ParseException {
        if (periodo == null || periodo.trim().length() == 0) return null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.parse(periodo.trim() + "-01");
    }
}
