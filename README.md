# GISS — Gestión Integral de la Seguridad Social

Aplicación **monolítica J2EE** que simula el sistema de gestión de pensiones y prestaciones de la Seguridad Social española, desarrollada con las tecnologías y estilos de programación de **2008**. Diseñada como objetivo de modernización para agentes de IA.

---

## Propósito

Este proyecto sirve como **aplicación legacy de referencia** para probar y demostrar agentes de modernización de código. Implementa intencionalmente:

- Patrones de diseño J2EE de la era 2008 (EJB 2.x, Struts 1.3, Hibernate 3.x)
- Código verboso sin generics, con `StringBuffer`, casts explícitos y sin anotaciones
- Integraciones con sistemas mainframe (COBOL/CICS mock)
- Descriptores XML en lugar de anotaciones (`ejb-jar.xml`, `struts-config.xml`, `.hbm.xml`)
- Arquitectura EAR: módulo EJB + módulo WAR desplegados en JBoss 4.2.3.GA

---

## Funcionalidades

### Gestión de Afiliados
- Alta, baja y modificación de afiliados al sistema de Seguridad Social
- Validación de NSS (Número Seguridad Social, 12 dígitos, control provincia 01-52)
- Validación de NIF/NIE, IBAN bancario y código postal español
- Baja por defunción para tramitar pensiones de viudedad/orfandad

### Gestión de Pensiones
- Solicitud de pensiones: jubilación, invalidez, viudedad, orfandad
- Flujo de expediente: EN_TRAMITE → APROBADA / DENEGADA
- Cálculo automático del importe según legislación 2008:
  - **Jubilación**: Base Reguladora = Σ(últimas 180 bases) / 210; porcentaje 50%+3%/año (tramo 15-25) + 2%/año (tramo 25-35)
  - **Viudedad**: 52% de la base reguladora del causante
  - **Orfandad**: 20% por huérfano menor de 18 (o 22 si estudia)
  - **Invalidez Parcial/Total/Absoluta**: 55% / 75% / 100% BR
  - Importe mínimo: 432,35 €/mes; máximo: 2.272,76 €/mes (valores 2008)

### Gestión de Pagos de Nómina
- Procesamiento mensual de nóminas vía transacción CICS `PNOM`
- Cálculo de retención IRPF (15% sobre importes anuales > 9.195,78 €)
- Prevención de pagos duplicados por periodo
- Conciliación bancaria con fichero CSV mock

### Historial de Cotizaciones
- Registro de periodos de cotización por empleador (CCC)
- Grupos de tarifa 01-11, regímenes: General, Autónomos, Agrario, Empleados del Hogar
- Cálculo de meses totales cotizados para determinación del derecho a pensión

### Gestión de Beneficiarios
- Registro de cónyuge/hijos beneficiarios de pensiones derivadas
- Control de vigencia (mayoría de edad, defunción, estudios)

### Gestión de Empleadores
- Alta y mantenimiento de empresas cotizantes (CCC)
- Clasificación por CNAE, régimen y número de trabajadores

### Notificaciones por Email
- Envío de notificaciones HTML vía JavaMail (JNDI `mail/GissMail`)
- Cola JMS asíncrona (`queue/GissNotificaciones`)
- Sistema de reintentos: máximo 3 intentos, 24h entre reintentos
- Tipos: alta confirmada, pensión resuelta, pago emitido, revalorización anual

### Procesos Batch (Quartz 1.6)
| Job | Cron | Descripción |
|-----|------|-------------|
| `JOB_NOMINA_MENSUAL` | `0 0 6 28 * ?` | Nómina mensual de pensiones |
| `JOB_REVALORIZACION_ANUAL` | `0 0 0 1 1 ?` | Revalorización IPC (4,1% por defecto) |
| `JOB_NOTIFICACION_MASIVA` | `0 0 2 * * ?` | Envío masivo de notificaciones pendientes |
| `JOB_CONCILIACION_BANCARIA` | `0 0 8 * * ?` | Conciliación de pagos con banco |

### Integración COBOL/CICS (Mock)
| Transacción | Descripción | Registro COPYBOOK |
|-------------|-------------|-------------------|
| `PNOM` | Pago nómina pensión | 100 bytes EBCDIC |
| `CSLD` | Consulta saldo histórico | NSS + respuesta saldo |
| `HCOT` | Historial cotizaciones | Cabecera + registros 50 bytes |
| `AAFL` | Alta afiliado mainframe | Datos personales codificados |

El cliente CICS simula latencia (50-200 ms), 2% de tasa de fallo aleatoria, y respuestas con layout COPYBOOK documentado en Javadoc.

### Seguridad
- Autenticación con hash SHA-256, bloqueo tras 3 intentos fallidos
- Roles: `ROL_FUNCIONARIO` < `ROL_SUPERVISOR` < `ROL_ADMIN`
- `SeguridadFilter`: protección de URLs por rol, prevención de sesión fijada
- Control de batch y auditoría restringidos a SUPERVISOR/ADMIN

### Auditoría
- Registro inmutable de todas las operaciones (EJB con `REQUIRES_NEW`)
- Trazabilidad: login, IP origen, NSS afectado, datos anteriores al cambio
- Consulta por fecha, usuario, NSS o tipo de acción

---

## Arquitectura

```
giss.ear
├── giss-ejb.jar          ← Módulo EJB
│   ├── Session Beans (Stateless, EJB 2.x)
│   │   ├── AfiliadoBean
│   │   ├── PensionBean
│   │   ├── CalculoPensionBean
│   │   ├── PagoBean
│   │   ├── CotizacionBean
│   │   ├── BeneficiarioBean
│   │   ├── EmpleadorBean
│   │   ├── NotificacionBean
│   │   ├── SeguridadBean
│   │   └── AuditoriaBean (REQUIRES_NEW)
│   ├── MDB
│   │   └── PagoMessageBean (queue/GissPagos)
│   └── META-INF/ejb-jar.xml
│
└── giss-web.war          ← Módulo Web
    ├── Struts 1.3 (ActionServlet, struts-config.xml)
    ├── Tiles 1.1 (tiles-defs.xml)
    ├── Commons Validator (validation.xml)
    ├── JSPs (vistas por módulo funcional)
    ├── CSS/JS corporativo (colores SS: #003087, #CC0000)
    └── WEB-INF/web.xml
```

### Capas de la aplicación

```
[JSP / HTML] → [ActionForm] → [Action (Struts)] → [ServiceLocator (JNDI)]
                                                         ↓
                                              [EJB Local Interface]
                                                         ↓
                                              [EJB Bean (lógica negocio)]
                                                         ↓
                                              [DAO (Hibernate 3.x HQL)]
                                                         ↓
                                              [Oracle 10g — JTA]
```

---

## Stack Tecnológico

| Componente | Tecnología | Versión |
|-----------|-----------|---------|
| Servidor de aplicaciones | JBoss | 4.2.3.GA |
| Framework web | Struts | 1.3.x |
| ORM | Hibernate | 3.2.x |
| Scheduler | Quartz | 1.6.x |
| Mensajería | JMS / JBoss MQ | — |
| Email | JavaMail | 1.4 |
| Base de datos | Oracle | 10g |
| Build | Apache Ant | 1.7.x |
| Tests | JUnit | 3.8.x |
| Logging | Log4j | 1.2.x |
| Java | J2SE | 1.5 (source/target) |

---

## Estructura del Proyecto

```
sample-app-java-j2ee/
├── build.xml                          ← Script de construcción Ant
├── build.properties                   ← Configuración del entorno (JBoss path, etc.)
├── sql/
│   ├── ddl_create_tables.sql          ← DDL Oracle (tablas, secuencias, índices)
│   ├── ddl_create_quartz_tables.sql   ← Tablas persistencia Quartz JobStoreTX
│   └── dml_datos_iniciales.sql        ← Datos de prueba (usuarios, afiliados, pensiones)
└── src/
    ├── main/
    │   ├── java/com/segsocial/giss/
    │   │   ├── afiliados/             ← Gestión de afiliados
    │   │   ├── pensiones/             ← Pensiones y expedientes
    │   │   ├── pagos/                 ← Pagos de nómina
    │   │   ├── cotizaciones/          ← Historial de cotizaciones
    │   │   ├── beneficiarios/         ← Beneficiarios de pensiones derivadas
    │   │   ├── empleadores/           ← Empresas cotizantes
    │   │   ├── notificaciones/        ← Notificaciones email + JMS
    │   │   ├── auditoria/             ← Registro de auditoría
    │   │   ├── seguridad/             ← Autenticación y control de acceso
    │   │   ├── batch/                 ← Jobs Quartz (nómina, IPC, notificaciones, conciliación)
    │   │   ├── integracion/cobol/     ← Cliente CICS/COBOL mock (PNOM, CSLD, HCOT, AAFL)
    │   │   ├── jms/                   ← Productores y MDB JMS
    │   │   └── common/                ← Utilidades, excepciones, BaseDAO, Constants
    │   ├── resources/
    │   │   ├── hibernate/             ← Mapeos .hbm.xml (todos los modelos)
    │   │   ├── META-INF/              ← ejb-jar.xml, application.xml
    │   │   ├── hibernate.cfg.xml
    │   │   ├── log4j.properties
    │   │   ├── quartz.properties
    │   │   ├── cics.properties        ← cics.mock=true por defecto
    │   │   └── messages/messages_es.properties
    │   └── webapp/
    │       ├── jsp/                   ← Vistas JSP por módulo funcional
    │       ├── css/giss.css           ← Estilos corporativos SS
    │       ├── js/giss.js             ← Validaciones cliente (NIF, NSS, IBAN, fechas)
    │       ├── index.jsp              ← Redirect a login
    │       └── WEB-INF/
    │           ├── web.xml
    │           ├── struts-config.xml
    │           ├── tiles-defs.xml
    │           ├── validation.xml
    │           ├── validator-rules.xml
    │           └── jboss-web.xml
    └── test/
        └── java/com/segsocial/giss/
            ├── common/NssValidatorTest.java
            ├── pensiones/CalculoPensionTest.java
            └── afiliados/AfiliadoDAOTest.java
```

---

## Construcción y Despliegue

### Requisitos previos

- JDK 1.5
- Apache Ant 1.7+
- JBoss 4.2.3.GA en `/opt/jboss-4.2.3.GA` (o configurar `build.properties`)
- Oracle 10g con schema `GISS` creado

### Preparar la base de datos

```sql
-- Conectar como DBA y crear el schema
CREATE USER giss IDENTIFIED BY giss123
  DEFAULT TABLESPACE users
  QUOTA UNLIMITED ON users;
GRANT CONNECT, RESOURCE TO giss;

-- Ejecutar como usuario giss:
@sql/ddl_create_tables.sql
@sql/ddl_create_quartz_tables.sql
@sql/dml_datos_iniciales.sql
```

### Configurar el DataSource en JBoss

Crear el fichero `$JBOSS_HOME/server/default/deploy/giss-ds.xml`:

```xml
<datasources>
  <local-tx-datasource>
    <jndi-name>GissDS</jndi-name>
    <connection-url>jdbc:oracle:thin:@localhost:1521:GISSDB</connection-url>
    <driver-class>oracle.jdbc.OracleDriver</driver-class>
    <user-name>giss</user-name>
    <password>giss123</password>
  </local-tx-datasource>
</datasources>
```

### Construir

```bash
# Construcción completa (clean + compile + test + EAR)
ant all

# Solo generar el EAR (sin tests)
ant ear

# Generar y desplegar en JBoss local
ant deploy
```

El EAR resultante se genera en `dist/giss.ear`.

### Usuarios por defecto

| Login | Password | Rol |
|-------|----------|-----|
| `admin` | `admin123` | ROL_ADMIN |
| `supervisor1` | `superv123` | ROL_SUPERVISOR |
| `funcionario1` | `func123` | ROL_FUNCIONARIO |

---

## Configuración

### Modo mock CICS (por defecto: activado)

En `src/main/resources/cics.properties`:

```properties
cics.mock=true   # false para conexión real al mainframe
cics.host=mainframe.seg-social.es
cics.port=2006
cics.timeout=5000
```

Con `cics.mock=true` el sistema simula las respuestas COBOL con latencia realista (50-200 ms) y un 2% de tasa de fallo aleatoria.

### Logging

Los logs se escriben en `/var/log/giss/`:

| Fichero | Contenido |
|---------|-----------|
| `giss-app.log` | Log general de la aplicación |
| `giss-auditoria.log` | Registro de auditoría de operaciones |
| `giss-batch.log` | Ejecución de jobs Quartz |

---

## Notas para la Modernización

Este proyecto contiene deliberadamente los siguientes patrones **legacy** que son candidatos a modernización:

- **EJB 2.x** → migrar a EJB 3.x con anotaciones o Spring beans
- **Struts 1.3** → migrar a Spring MVC, JSF o API REST
- **Hibernate 3.x XML** → migrar a JPA/Hibernate 5+ con anotaciones
- **Raw collections** → migrar a Java Generics (Java 5+)
- **ServiceLocator** → migrar a inyección de dependencias (CDI / Spring)
- **JSPs con scriptlets** → migrar a JSTL, Thymeleaf o framework moderno
- **Log4j 1.2** → migrar a SLF4J + Logback o Log4j 2
- **Ant** → migrar a Maven o Gradle
- **JUnit 3.x** → migrar a JUnit 5 + Mockito
- **SHA-256 manual** → usar Spring Security o librería de hashing moderna
- **JDBC/JTA manual** → usar Spring Data JPA con transacciones declarativas
