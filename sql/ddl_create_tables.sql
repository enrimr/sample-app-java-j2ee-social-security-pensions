-- ============================================================================
-- DDL Oracle: Creación de tablas para la aplicación GISS
-- Gestión Integral de la Seguridad Social
--
-- Base de datos: Oracle 10g
-- Schema: GISS
-- Versión: 1.0.0
-- Fecha: 2008
-- ============================================================================

-- Eliminar tablas en orden inverso de dependencias (si existen)
-- EXEC para ignorar errores si no existen
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_AUDITORIA CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_NOTIFICACIONES CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_PAGOS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_BENEFICIARIOS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_COTIZACIONES CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_EXPEDIENTE_ESTADOS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_EXPEDIENTES CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_PENSIONES CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_EMPLEADORES CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_AFILIADOS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE GISS_USUARIOS CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN NULL; END;
/

-- ============================================================================
-- TABLA: GISS_USUARIOS
-- Usuarios del sistema (funcionarios, supervisores, administradores)
-- ============================================================================
CREATE TABLE GISS_USUARIOS (
    ID_USUARIO              NUMBER(10)      NOT NULL,
    VERSION                 NUMBER(5)       DEFAULT 0 NOT NULL,
    LOGIN                   VARCHAR2(50)    NOT NULL,
    PASSWORD_HASH           VARCHAR2(64)    NOT NULL,  -- SHA-256 hex
    ROL                     VARCHAR2(30)    NOT NULL,  -- ROL_FUNCIONARIO|ROL_SUPERVISOR|ROL_ADMIN
    NOMBRE                  VARCHAR2(100),
    APELLIDOS               VARCHAR2(150),
    EMAIL                   VARCHAR2(100),
    ACTIVO                  NUMBER(1)       DEFAULT 1 NOT NULL,
    BLOQUEADO               NUMBER(1)       DEFAULT 0 NOT NULL,
    INTENTOS_FALLIDOS       NUMBER(2)       DEFAULT 0 NOT NULL,
    FECHA_CADUCIDAD_PASSWORD DATE,
    FECHA_ULTIMO_ACCESO     TIMESTAMP,
    FECHA_ULTIMO_CAMBIO_PASS DATE,
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    FECHA_MODIFICACION      TIMESTAMP,
    USUARIO_CREACION        VARCHAR2(50),
    USUARIO_MODIFICACION    VARCHAR2(50),
    CONSTRAINT PK_USUARIOS PRIMARY KEY (ID_USUARIO),
    CONSTRAINT UK_USUARIOS_LOGIN UNIQUE (LOGIN)
);

-- ============================================================================
-- TABLA: GISS_AFILIADOS
-- Ciudadanos afiliados al sistema de Seguridad Social
-- ============================================================================
CREATE TABLE GISS_AFILIADOS (
    NSS                     VARCHAR2(12)    NOT NULL,  -- Número Seguridad Social
    VERSION                 NUMBER(5)       DEFAULT 0 NOT NULL,
    NIF                     VARCHAR2(15)    NOT NULL,
    NOMBRE                  VARCHAR2(60)    NOT NULL,
    APELLIDO1               VARCHAR2(60)    NOT NULL,
    APELLIDO2               VARCHAR2(60),
    FECHA_NACIMIENTO        DATE            NOT NULL,
    SEXO                    VARCHAR2(1)     NOT NULL,  -- H|M
    PAIS_NACIMIENTO         VARCHAR2(3),               -- ISO 3166-1 alfa-3
    MUNICIPIO_NACIMIENTO    VARCHAR2(100),
    -- Domicilio
    DOMICILIO               VARCHAR2(200),
    MUNICIPIO               VARCHAR2(100),
    CODIGO_POSTAL           VARCHAR2(5),
    PROVINCIA               VARCHAR2(50),
    CODIGO_PROVINCIA        VARCHAR2(2),
    PAIS_RESIDENCIA         VARCHAR2(3),
    -- Contacto
    TELEFONO                VARCHAR2(15),
    EMAIL                   VARCHAR2(100),
    -- Datos bancarios
    IBAN                    VARCHAR2(24),
    ENTIDAD_BANCARIA        VARCHAR2(100),
    -- Afiliación
    FECHA_ALTA              DATE,
    FECHA_BAJA              DATE,
    CAUSA_BAJA              VARCHAR2(50),
    ESTADO                  VARCHAR2(20)    NOT NULL,  -- ALTA|BAJA|BAJA_DEFUNCION
    REGIMEN                 VARCHAR2(30)    NOT NULL,  -- GENERAL|AUTONOMOS|AGRARIO|EMPLEADOS_HOGAR
    -- Auditoría
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    FECHA_MODIFICACION      TIMESTAMP,
    USUARIO_CREACION        VARCHAR2(50),
    USUARIO_MODIFICACION    VARCHAR2(50),
    CONSTRAINT PK_AFILIADOS PRIMARY KEY (NSS),
    CONSTRAINT UK_AFILIADOS_NIF UNIQUE (NIF)
);

-- ============================================================================
-- TABLA: GISS_EMPLEADORES
-- Empresas y autónomos que cotizan por sus trabajadores
-- ============================================================================
CREATE TABLE GISS_EMPLEADORES (
    CCC                     VARCHAR2(20)    NOT NULL,  -- Código Cuenta Cotización
    VERSION                 NUMBER(5)       DEFAULT 0 NOT NULL,
    RAZON_SOCIAL            VARCHAR2(150)   NOT NULL,
    NIF                     VARCHAR2(15)    NOT NULL,
    DOMICILIO               VARCHAR2(200),
    MUNICIPIO               VARCHAR2(100),
    CODIGO_POSTAL           VARCHAR2(5),
    PROVINCIA               VARCHAR2(50),
    CODIGO_PROVINCIA        VARCHAR2(2),
    TELEFONO                VARCHAR2(15),
    EMAIL                   VARCHAR2(100),
    CNAE                    VARCHAR2(4),
    REGIMEN                 VARCHAR2(20),
    NUM_TRABAJADORES        NUMBER(6),
    ESTADO                  VARCHAR2(15)    NOT NULL,  -- ACTIVO|BAJA|SUSPENDIDO
    FECHA_ALTA              DATE,
    FECHA_BAJA              DATE,
    MOTIVO_BAJA             VARCHAR2(200),
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    FECHA_MODIFICACION      TIMESTAMP,
    USUARIO_CREACION        VARCHAR2(50),
    USUARIO_MODIFICACION    VARCHAR2(50),
    CONSTRAINT PK_EMPLEADORES PRIMARY KEY (CCC),
    CONSTRAINT UK_EMPLEADORES_NIF UNIQUE (NIF)
);

-- ============================================================================
-- TABLA: GISS_PENSIONES
-- Pensiones activas, en trámite o históricas
-- ============================================================================
CREATE TABLE GISS_PENSIONES (
    ID_PENSION              NUMBER(10)      NOT NULL,
    VERSION                 NUMBER(5)       DEFAULT 0 NOT NULL,
    NSS                     VARCHAR2(12)    NOT NULL,
    TIPO_PENSION            VARCHAR2(20)    NOT NULL,  -- JUBILACION|INVALIDEZ|VIUDEDAD|ORFANDAD
    ESTADO                  VARCHAR2(20)    NOT NULL,  -- EN_TRAMITE|APROBADA|DENEGADA|SUSPENDIDA
    IMPORTE_MENSUAL         NUMBER(13,2),
    BASE_REGULADORA         NUMBER(13,2),
    PORCENTAJE_CONTRIBUTIVO NUMBER(5,2),
    ANYOS_COTIZADOS         NUMBER(3),
    MESES_COTIZADOS         NUMBER(4),
    ID_EXPEDIENTE           NUMBER(10),
    PERIODO_ULTIMO_PAGO     VARCHAR2(7),               -- yyyy-MM
    FECHA_INICIO            DATE,
    FECHA_FIN               DATE,
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    FECHA_MODIFICACION      TIMESTAMP,
    USUARIO_CREACION        VARCHAR2(50),
    USUARIO_MODIFICACION    VARCHAR2(50),
    CONSTRAINT PK_PENSIONES PRIMARY KEY (ID_PENSION),
    CONSTRAINT FK_PENSIONES_AFILIADO FOREIGN KEY (NSS) REFERENCES GISS_AFILIADOS(NSS)
);

-- ============================================================================
-- TABLA: GISS_EXPEDIENTES
-- Expedientes administrativos de solicitudes de pensión
-- ============================================================================
CREATE TABLE GISS_EXPEDIENTES (
    ID_EXPEDIENTE           NUMBER(10)      NOT NULL,
    VERSION                 NUMBER(5)       DEFAULT 0 NOT NULL,
    NUMERO_EXPEDIENTE       VARCHAR2(20)    NOT NULL,  -- YYYY-PP-NNNNNN
    NSS                     VARCHAR2(12)    NOT NULL,
    TIPO_PENSION            VARCHAR2(20)    NOT NULL,
    ESTADO                  VARCHAR2(30)    NOT NULL,
    ID_PENSION              NUMBER(10),
    MOTIVO_SOLICITUD        VARCHAR2(2000),
    FUNCIONARIO_RESOLUTOR   VARCHAR2(50),
    FECHA_RESOLUCION        DATE,
    OBSERVACIONES_RESOLUCION VARCHAR2(2000),
    FECHA_SOLICITUD         DATE            NOT NULL,
    FECHA_LIMITE_RESOLUCION DATE,
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    FECHA_MODIFICACION      TIMESTAMP,
    USUARIO_CREACION        VARCHAR2(50),
    USUARIO_MODIFICACION    VARCHAR2(50),
    CONSTRAINT PK_EXPEDIENTES PRIMARY KEY (ID_EXPEDIENTE),
    CONSTRAINT UK_EXPEDIENTES_NUMERO UNIQUE (NUMERO_EXPEDIENTE),
    CONSTRAINT FK_EXPEDIENTES_AFILIADO FOREIGN KEY (NSS) REFERENCES GISS_AFILIADOS(NSS)
);

-- ============================================================================
-- TABLA: GISS_EXPEDIENTE_ESTADOS
-- Historial de estados de los expedientes (colección Hibernate)
-- ============================================================================
CREATE TABLE GISS_EXPEDIENTE_ESTADOS (
    ID_EXPEDIENTE           NUMBER(10)      NOT NULL,
    ORDEN                   NUMBER(5)       NOT NULL,
    ESTADO_HISTORICO        VARCHAR2(100),
    CONSTRAINT PK_EXPEDIENTE_ESTADOS PRIMARY KEY (ID_EXPEDIENTE, ORDEN),
    CONSTRAINT FK_EXPEST_EXPEDIENTE FOREIGN KEY (ID_EXPEDIENTE) REFERENCES GISS_EXPEDIENTES(ID_EXPEDIENTE)
);

-- ============================================================================
-- TABLA: GISS_COTIZACIONES
-- Historial de períodos de cotización de los afiliados
-- ============================================================================
CREATE TABLE GISS_COTIZACIONES (
    ID_COTIZACION           NUMBER(10)      NOT NULL,
    VERSION                 NUMBER(5)       DEFAULT 0 NOT NULL,
    NSS                     VARCHAR2(12)    NOT NULL,
    CCC_EMPLEADOR           VARCHAR2(20)    NOT NULL,
    PERIODO_DESDE           DATE            NOT NULL,
    PERIODO_HASTA           DATE            NOT NULL,
    BASE_CC                 NUMBER(13,2),              -- Base Contingencias Comunes
    BASE_CP                 NUMBER(13,2),              -- Base Contingencias Profesionales
    CUOTA_OBRERA            NUMBER(11,2),
    CUOTA_PATRONAL          NUMBER(11,2),
    GRUPO_TARIFA            VARCHAR2(2),               -- 01-11
    REGIMEN                 VARCHAR2(20)    NOT NULL,
    JORNADA_PARCIAL         NUMBER(1)       DEFAULT 0 NOT NULL,
    PORCENTAJE_JORNADA      NUMBER(5,2),
    SITUACION_ESPECIAL      VARCHAR2(50),
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    FECHA_MODIFICACION      TIMESTAMP,
    USUARIO_CREACION        VARCHAR2(50),
    USUARIO_MODIFICACION    VARCHAR2(50),
    CONSTRAINT PK_COTIZACIONES PRIMARY KEY (ID_COTIZACION),
    CONSTRAINT FK_COTIZACIONES_AFILIADO FOREIGN KEY (NSS) REFERENCES GISS_AFILIADOS(NSS)
);

-- ============================================================================
-- TABLA: GISS_PAGOS
-- Pagos de nóminas procesados vía CICS/COBOL
-- ============================================================================
CREATE TABLE GISS_PAGOS (
    ID_PAGO                 NUMBER(10)      NOT NULL,
    VERSION                 NUMBER(5)       DEFAULT 0 NOT NULL,
    ID_PENSION              NUMBER(10)      NOT NULL,
    NSS                     VARCHAR2(12)    NOT NULL,
    PERIODO_NOMINA          VARCHAR2(7)     NOT NULL,  -- yyyy-MM
    IMPORTE_BRUTO           NUMBER(13,2)    NOT NULL,
    IMPORTE_IRPF            NUMBER(13,2)    NOT NULL,
    IMPORTE_NETO            NUMBER(13,2)    NOT NULL,
    IBAN_DESTINO            VARCHAR2(24)    NOT NULL,
    REFERENCIA_COBOL        VARCHAR2(20),
    CODIGO_TRANSACCION      VARCHAR2(4),               -- PNOM|CSLD|HCOT|AAFL
    ESTADO_PAGO             VARCHAR2(10)    NOT NULL,  -- PENDIENTE|PROCESADO|RECHAZADO|ANULADO
    TIPO_PAGO               VARCHAR2(20),
    MOTIVO_ANULACION        VARCHAR2(500),
    FECHA_PAGO              TIMESTAMP,
    FECHA_ANULACION         TIMESTAMP,
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    FECHA_MODIFICACION      TIMESTAMP,
    USUARIO_CREACION        VARCHAR2(50),
    USUARIO_MODIFICACION    VARCHAR2(50),
    CONSTRAINT PK_PAGOS PRIMARY KEY (ID_PAGO),
    CONSTRAINT FK_PAGOS_PENSION FOREIGN KEY (ID_PENSION) REFERENCES GISS_PENSIONES(ID_PENSION),
    CONSTRAINT UK_PAGOS_PENSION_PERIODO UNIQUE (ID_PENSION, PERIODO_NOMINA)
);

-- ============================================================================
-- TABLA: GISS_BENEFICIARIOS
-- Personas que reciben pensiones derivadas (viudedad/orfandad)
-- ============================================================================
CREATE TABLE GISS_BENEFICIARIOS (
    ID_BENEFICIARIO         NUMBER(10)      NOT NULL,
    VERSION                 NUMBER(5)       DEFAULT 0 NOT NULL,
    NSS_ASEGURADO           VARCHAR2(12)    NOT NULL,
    ID_PENSION              NUMBER(10),
    NIF                     VARCHAR2(15)    NOT NULL,
    NOMBRE                  VARCHAR2(60)    NOT NULL,
    APELLIDO1               VARCHAR2(60)    NOT NULL,
    APELLIDO2               VARCHAR2(60),
    FECHA_NACIMIENTO        DATE            NOT NULL,
    TIPO_VINCULO            VARCHAR2(20)    NOT NULL,  -- CONYUGE|HIJO|HUERFANO|PADRE|HERMANO
    PORCENTAJE_PENSION      NUMBER(5,2),
    IBAN                    VARCHAR2(24),
    ESTADO                  VARCHAR2(25)    NOT NULL,
    FECHA_ALTA              DATE,
    FECHA_BAJA              DATE,
    MOTIVO_BAJA             VARCHAR2(200),
    ESTUDIOS_ACTIVOS        NUMBER(1)       DEFAULT 0,
    CENTRO_ESTUDIOS         VARCHAR2(200),
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    FECHA_MODIFICACION      TIMESTAMP,
    USUARIO_CREACION        VARCHAR2(50),
    USUARIO_MODIFICACION    VARCHAR2(50),
    CONSTRAINT PK_BENEFICIARIOS PRIMARY KEY (ID_BENEFICIARIO)
);

-- ============================================================================
-- TABLA: GISS_NOTIFICACIONES
-- Historial de notificaciones por email enviadas a los afiliados
-- ============================================================================
CREATE TABLE GISS_NOTIFICACIONES (
    ID_NOTIFICACION         NUMBER(10)      NOT NULL,
    VERSION                 NUMBER(5)       DEFAULT 0 NOT NULL,
    NSS                     VARCHAR2(12)    NOT NULL,
    EMAIL_DESTINATARIO      VARCHAR2(100)   NOT NULL,
    TIPO_NOTIFICACION       VARCHAR2(50)    NOT NULL,
    ASUNTO                  VARCHAR2(200)   NOT NULL,
    CUERPO_HTML             CLOB            NOT NULL,
    ESTADO_ENVIO            VARCHAR2(15)    NOT NULL,  -- PENDIENTE|ENVIADA|FALLIDA
    INTENTOS                NUMBER(2)       DEFAULT 0 NOT NULL,
    PROXIMO_INTENTO         TIMESTAMP,
    ULTIMO_ERROR            VARCHAR2(500),
    FECHA_ENVIO             TIMESTAMP,
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    FECHA_MODIFICACION      TIMESTAMP,
    USUARIO_CREACION        VARCHAR2(50),
    USUARIO_MODIFICACION    VARCHAR2(50),
    CONSTRAINT PK_NOTIFICACIONES PRIMARY KEY (ID_NOTIFICACION)
);

-- ============================================================================
-- TABLA: GISS_AUDITORIA
-- Registro de auditoría inmutable de todas las operaciones del sistema
-- ============================================================================
CREATE TABLE GISS_AUDITORIA (
    ID_AUDITORIA            NUMBER(10)      NOT NULL,
    LOGIN                   VARCHAR2(50),
    ACCION                  VARCHAR2(50)    NOT NULL,
    NSS_AFECTADO            VARCHAR2(12),
    DESCRIPCION             VARCHAR2(500),
    DATOS_ANTERIORES        CLOB,
    IP_ORIGEN               VARCHAR2(50),
    FECHA_ACCION            TIMESTAMP       NOT NULL,
    FECHA_CREACION          TIMESTAMP       NOT NULL,
    USUARIO_CREACION        VARCHAR2(50),
    CONSTRAINT PK_AUDITORIA PRIMARY KEY (ID_AUDITORIA)
);

-- ============================================================================
-- SECUENCIAS Oracle para PKs autogeneradas
-- ============================================================================
CREATE SEQUENCE SEQ_USUARIOS      START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_PENSIONES     START WITH 1000 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_EXPEDIENTES   START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_COTIZACIONES  START WITH 1 INCREMENT BY 1 CACHE 20 NOCYCLE;
CREATE SEQUENCE SEQ_PAGOS         START WITH 1 INCREMENT BY 1 CACHE 20 NOCYCLE;
CREATE SEQUENCE SEQ_BENEFICIARIOS START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE SEQ_NOTIFICACIONES START WITH 1 INCREMENT BY 1 CACHE 10 NOCYCLE;
CREATE SEQUENCE SEQ_AUDITORIA     START WITH 1 INCREMENT BY 1 CACHE 50 NOCYCLE;

-- ============================================================================
-- ÍNDICES para mejorar el rendimiento de las consultas frecuentes
-- ============================================================================

-- Afiliados
CREATE INDEX IDX_AFILIADOS_NIF      ON GISS_AFILIADOS(NIF);
CREATE INDEX IDX_AFILIADOS_ESTADO   ON GISS_AFILIADOS(ESTADO);
CREATE INDEX IDX_AFILIADOS_MUNICIPIO ON GISS_AFILIADOS(MUNICIPIO);

-- Pensiones
CREATE INDEX IDX_PENSIONES_NSS     ON GISS_PENSIONES(NSS);
CREATE INDEX IDX_PENSIONES_ESTADO  ON GISS_PENSIONES(ESTADO);
CREATE INDEX IDX_PENSIONES_TIPO    ON GISS_PENSIONES(TIPO_PENSION);

-- Cotizaciones
CREATE INDEX IDX_COTIZACIONES_NSS  ON GISS_COTIZACIONES(NSS);
CREATE INDEX IDX_COTIZACIONES_CCC  ON GISS_COTIZACIONES(CCC_EMPLEADOR);
CREATE INDEX IDX_COTIZACIONES_PERIODO ON GISS_COTIZACIONES(PERIODO_DESDE);

-- Pagos
CREATE INDEX IDX_PAGOS_NSS         ON GISS_PAGOS(NSS);
CREATE INDEX IDX_PAGOS_PERIODO     ON GISS_PAGOS(PERIODO_NOMINA);
CREATE INDEX IDX_PAGOS_ESTADO      ON GISS_PAGOS(ESTADO_PAGO);

-- Auditoría
CREATE INDEX IDX_AUDITORIA_FECHA   ON GISS_AUDITORIA(FECHA_ACCION);
CREATE INDEX IDX_AUDITORIA_LOGIN   ON GISS_AUDITORIA(LOGIN);
CREATE INDEX IDX_AUDITORIA_NSS     ON GISS_AUDITORIA(NSS_AFECTADO);
CREATE INDEX IDX_AUDITORIA_ACCION  ON GISS_AUDITORIA(ACCION);

-- Notificaciones
CREATE INDEX IDX_NOTIF_NSS         ON GISS_NOTIFICACIONES(NSS);
CREATE INDEX IDX_NOTIF_ESTADO      ON GISS_NOTIFICACIONES(ESTADO_ENVIO);
CREATE INDEX IDX_NOTIF_PROX_INTENTO ON GISS_NOTIFICACIONES(PROXIMO_INTENTO);

COMMIT;
