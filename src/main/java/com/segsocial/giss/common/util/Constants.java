package com.segsocial.giss.common.util;

/**
 * Constantes globales de la aplicacion GISS.
 * Contiene nombres JNDI, codigos de roles, tipos de pension, estados y
 * otros valores constantes utilizados en toda la aplicacion.
 *
 * @author GISS Development Team
 * @version 1.0
 * @since 2008
 */
public final class Constants {

    private Constants() {
        // Clase de constantes - no instanciable
    }

    // ==========================================================================
    // NOMBRES JNDI DE EJBS
    // ==========================================================================
    public static final String JNDI_AFILIADO_LOCAL_HOME        = "giss/AfiliadoBean/local";
    public static final String JNDI_PENSION_LOCAL_HOME         = "giss/PensionBean/local";
    public static final String JNDI_CALCULO_PENSION_LOCAL_HOME = "giss/CalculoPensionBean/local";
    public static final String JNDI_PAGO_LOCAL_HOME            = "giss/PagoBean/local";
    public static final String JNDI_COTIZACION_LOCAL_HOME      = "giss/CotizacionBean/local";
    public static final String JNDI_BENEFICIARIO_LOCAL_HOME    = "giss/BeneficiarioBean/local";
    public static final String JNDI_EMPLEADOR_LOCAL_HOME       = "giss/EmpleadorBean/local";
    public static final String JNDI_EXPEDIENTE_LOCAL_HOME      = "giss/ExpedienteBean/local";
    public static final String JNDI_NOTIFICACION_LOCAL_HOME    = "giss/NotificacionBean/local";
    public static final String JNDI_BATCH_CONTROL_LOCAL_HOME   = "giss/BatchControlBean/local";
    public static final String JNDI_INTEGRACION_COBOL_LOCAL    = "giss/IntegracionCobolBean/local";
    public static final String JNDI_SEGURIDAD_LOCAL_HOME       = "giss/SeguridadBean/local";
    public static final String JNDI_AUDITORIA_LOCAL_HOME       = "giss/AuditoriaBean/local";

    // ==========================================================================
    // DATASOURCES Y RECURSOS JNDI
    // ==========================================================================
    public static final String JNDI_DATASOURCE              = "java:/GissDS";
    public static final String JNDI_JMS_CONN_FACTORY        = "java:/JmsXA";
    public static final String JNDI_COLA_PAGOS              = "queue/GissPagoQueue";
    public static final String JNDI_COLA_NOTIFICACIONES     = "queue/GissNotificacionQueue";
    public static final String JNDI_MAIL_SESSION            = "java:/GissMail";

    // ==========================================================================
    // ROLES DE USUARIO
    // ==========================================================================
    public static final String ROL_FUNCIONARIO  = "FUNCIONARIO";
    public static final String ROL_SUPERVISOR   = "SUPERVISOR";
    public static final String ROL_ADMIN        = "ADMIN";

    // ==========================================================================
    // TIPOS DE PENSION
    // ==========================================================================
    public static final String PENSION_JUBILACION  = "JUBILACION";
    public static final String PENSION_INVALIDEZ   = "INVALIDEZ";
    public static final String PENSION_VIUDEDAD    = "VIUDEDAD";
    public static final String PENSION_ORFANDAD    = "ORFANDAD";

    // Aliases para uso en ActionForms y Actions
    public static final String TIPO_PENSION_JUBILACION = PENSION_JUBILACION;
    public static final String TIPO_PENSION_INVALIDEZ  = PENSION_INVALIDEZ;
    public static final String TIPO_PENSION_VIUDEDAD   = PENSION_VIUDEDAD;
    public static final String TIPO_PENSION_ORFANDAD   = PENSION_ORFANDAD;

    // ==========================================================================
    // ESTADOS DE PENSION
    // ==========================================================================
    public static final String ESTADO_PENSION_SOLICITADA   = "SOLICITADA";
    public static final String ESTADO_PENSION_EN_TRAMITE   = "EN_TRAMITE";
    public static final String ESTADO_PENSION_APROBADA     = "APROBADA";
    public static final String ESTADO_PENSION_DENEGADA     = "DENEGADA";
    public static final String ESTADO_PENSION_SUSPENDIDA   = "SUSPENDIDA";

    // ==========================================================================
    // ESTADOS DE AFILIADO
    // ==========================================================================
    public static final String ESTADO_AFILIADO_ALTA            = "ALTA";
    public static final String ESTADO_AFILIADO_BAJA            = "BAJA";
    public static final String ESTADO_AFILIADO_BAJA_DEFUNCION  = "BAJA_DEFUNCION";

    // ==========================================================================
    // TIPOS DE PAGO
    // ==========================================================================
    public static final String TIPO_PAGO_NOMINA               = "NOMINA";
    public static final String TIPO_PAGO_EXTRAORDINARIO       = "PAGO_EXTRAORDINARIO";
    public static final String TIPO_PAGO_DEVOLUCION           = "DEVOLUCION";

    // ==========================================================================
    // ESTADOS DE PAGO
    // ==========================================================================
    public static final String ESTADO_PAGO_PENDIENTE   = "PENDIENTE";
    public static final String ESTADO_PAGO_PROCESADO   = "PROCESADO";
    public static final String ESTADO_PAGO_RECHAZADO   = "RECHAZADO";

    // ==========================================================================
    // REGIMENES DE COTIZACION
    // ==========================================================================
    public static final String REGIMEN_GENERAL          = "GENERAL";
    public static final String REGIMEN_AUTONOMOS        = "AUTONOMOS";
    public static final String REGIMEN_AGRARIO          = "AGRARIO";
    public static final String REGIMEN_EMPLEADOS_HOGAR  = "EMPLEADOS_HOGAR";

    // ==========================================================================
    // TIPOS DE VINCULO BENEFICIARIO
    // ==========================================================================
    public static final String VINCULO_CONYUGE  = "CONYUGE";
    public static final String VINCULO_HIJO     = "HIJO";
    public static final String VINCULO_HUERFANO = "HUERFANO";
    public static final String VINCULO_PADRE    = "PADRE";

    // ==========================================================================
    // NOMBRES DE JOBS BATCH
    // ==========================================================================
    public static final String JOB_NOMINA                = "JOB_NOMINA_MENSUAL";
    public static final String JOB_REVALORIZACION        = "JOB_REVALORIZACION_ANUAL";
    public static final String JOB_NOTIFICACION_MASIVA   = "JOB_NOTIFICACION_MASIVA";
    public static final String JOB_CONCILIACION          = "JOB_CONCILIACION_BANCARIA";

    // ==========================================================================
    // TRANSACCIONES CICS COBOL
    // ==========================================================================
    public static final String CICS_TX_CONSULTA_SALDO           = "CSLD";
    public static final String CICS_TX_PAGO_NOMINA              = "PNOM";
    public static final String CICS_TX_HISTORIAL_COTIZACIONES   = "HCOT";
    public static final String CICS_TX_CONSULTA_AFILIADO        = "CAFL";
    public static final String CICS_TX_ALTA_AFILIADO            = "AAFL";

    // ==========================================================================
    // ATRIBUTOS DE SESION HTTP
    // ==========================================================================
    public static final String SESION_USUARIO          = "usuarioSesion";
    public static final String SESION_ULTIMO_ACCESO    = "ultimoAcceso";

    // ==========================================================================
    // PARAMETROS DE CALCULO DE PENSIONES (valores 2008)
    // ==========================================================================
    public static final int    ANYOS_MIN_JUBILACION            = 15;
    public static final int    ANYOS_COMPLETOS_JUBILACION      = 35;
    public static final int    EDAD_MIN_JUBILACION             = 65;
    public static final double PORCENTAJE_VIUDEDAD             = 0.52;
    public static final double PORCENTAJE_MIN_JUBILACION       = 0.50;
    public static final double PORCENTAJE_MAX_JUBILACION       = 1.00;
    public static final int    MESES_BASE_REGULADORA           = 180;   // ultimos 15 anyos

    // ==========================================================================
    // FORMATO DE FECHAS
    // ==========================================================================
    public static final String FORMATO_FECHA_PANTALLA   = "dd/MM/yyyy";
    public static final String FORMATO_FECHA_BD         = "yyyy-MM-dd";
    public static final String FORMATO_PERIODO          = "yyyy-MM";

    // ==========================================================================
    // INTENTOS FALLIDOS ANTES DE BLOQUEO
    // ==========================================================================
    public static final int MAX_INTENTOS_LOGIN = 3;

    // ==========================================================================
    // TAMANO DE PAGINA PARA LISTADOS
    // ==========================================================================
    public static final int TAMANO_PAGINA = 20;
}
