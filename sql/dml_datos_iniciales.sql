-- ============================================================================
-- DML: Datos iniciales para la aplicación GISS
-- Usuarios del sistema, afiliados de prueba y datos de referencia
--
-- Ejecutar DESPUÉS de ddl_create_tables.sql
-- ============================================================================

-- ============================================================================
-- USUARIOS DEL SISTEMA
-- Contraseñas (SHA-256 hex):
--   admin123   -> 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a
--   func123    -> 8b6d7b7a8e5a8b7a6d5e4f3b2a1c9d8e7f6a5b4c3d2e1f0a9b8c7d6e5f4a3b2
--   superv123  -> a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3
-- ============================================================================
INSERT INTO GISS_USUARIOS (ID_USUARIO, LOGIN, PASSWORD_HASH, ROL, NOMBRE, APELLIDOS, EMAIL,
                            ACTIVO, BLOQUEADO, INTENTOS_FALLIDOS, FECHA_CREACION)
VALUES (SEQ_USUARIOS.NEXTVAL, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a',
        'ROL_ADMIN', 'Administrador', 'Sistema GISS', 'admin@seg-social.es',
        1, 0, 0, SYSTIMESTAMP);

INSERT INTO GISS_USUARIOS (ID_USUARIO, LOGIN, PASSWORD_HASH, ROL, NOMBRE, APELLIDOS, EMAIL,
                            ACTIVO, BLOQUEADO, INTENTOS_FALLIDOS, FECHA_CREACION)
VALUES (SEQ_USUARIOS.NEXTVAL, 'supervisor1', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3',
        'ROL_SUPERVISOR', 'María', 'García López', 'mgarcia@seg-social.es',
        1, 0, 0, SYSTIMESTAMP);

INSERT INTO GISS_USUARIOS (ID_USUARIO, LOGIN, PASSWORD_HASH, ROL, NOMBRE, APELLIDOS, EMAIL,
                            ACTIVO, BLOQUEADO, INTENTOS_FALLIDOS, FECHA_CREACION)
VALUES (SEQ_USUARIOS.NEXTVAL, 'funcionario1', '8b6d7b7a8e5a8b7a6d5e4f3b2a1c9d8e7f6a5b4c3d2e1f0a9b8c7d6e5f4a3b2',
        'ROL_FUNCIONARIO', 'José', 'Martínez Pérez', 'jmartinez@seg-social.es',
        1, 0, 0, SYSTIMESTAMP);

INSERT INTO GISS_USUARIOS (ID_USUARIO, LOGIN, PASSWORD_HASH, ROL, NOMBRE, APELLIDOS, EMAIL,
                            ACTIVO, BLOQUEADO, INTENTOS_FALLIDOS, FECHA_CREACION)
VALUES (SEQ_USUARIOS.NEXTVAL, 'funcionario2', '8b6d7b7a8e5a8b7a6d5e4f3b2a1c9d8e7f6a5b4c3d2e1f0a9b8c7d6e5f4a3b2',
        'ROL_FUNCIONARIO', 'Carmen', 'Rodríguez Sánchez', 'crodriguez@seg-social.es',
        1, 0, 0, SYSTIMESTAMP);

-- ============================================================================
-- EMPLEADORES DE PRUEBA
-- ============================================================================
INSERT INTO GISS_EMPLEADORES (CCC, RAZON_SOCIAL, NIF, DOMICILIO, MUNICIPIO, CODIGO_POSTAL,
                               PROVINCIA, CODIGO_PROVINCIA, CNAE, REGIMEN, NUM_TRABAJADORES,
                               ESTADO, FECHA_ALTA, FECHA_CREACION)
VALUES ('28-0101-1234567890-01', 'CONSTRUCCIONES GARCIA Y ASOCIADOS SL',
        'B12345678', 'Calle Mayor, 15', 'Madrid', '28013',
        'Madrid', '28', '4120', 'GENERAL', 45,
        'ACTIVO', TO_DATE('01/01/2000', 'DD/MM/YYYY'), SYSTIMESTAMP);

INSERT INTO GISS_EMPLEADORES (CCC, RAZON_SOCIAL, NIF, DOMICILIO, MUNICIPIO, CODIGO_POSTAL,
                               PROVINCIA, CODIGO_PROVINCIA, CNAE, REGIMEN, NUM_TRABAJADORES,
                               ESTADO, FECHA_ALTA, FECHA_CREACION)
VALUES ('08-0502-9876543210-02', 'DISTRIBUCIONES NORTE SA',
        'A98765432', 'Avenida Diagonal, 456', 'Barcelona', '08029',
        'Barcelona', '08', '4641', 'GENERAL', 120,
        'ACTIVO', TO_DATE('15/03/1998', 'DD/MM/YYYY'), SYSTIMESTAMP);

INSERT INTO GISS_EMPLEADORES (CCC, RAZON_SOCIAL, NIF, DOMICILIO, MUNICIPIO, CODIGO_POSTAL,
                               PROVINCIA, CODIGO_PROVINCIA, CNAE, REGIMEN, NUM_TRABAJADORES,
                               ESTADO, FECHA_ALTA, FECHA_CREACION)
VALUES ('41-0803-1122334455-03', 'AGRICOLA SEVILLANA CB',
        'E11223344', 'Camino Rural, km 5', 'Sevilla', '41001',
        'Sevilla', '41', '0111', 'AGRARIO', 8,
        'ACTIVO', TO_DATE('01/07/2001', 'DD/MM/YYYY'), SYSTIMESTAMP);

-- ============================================================================
-- AFILIADOS DE PRUEBA
-- ============================================================================
-- Afiliado 1: Juan García (pensión de jubilación en trámite)
INSERT INTO GISS_AFILIADOS (NSS, NIF, NOMBRE, APELLIDO1, APELLIDO2, FECHA_NACIMIENTO, SEXO,
                              DOMICILIO, MUNICIPIO, CODIGO_POSTAL, PROVINCIA, CODIGO_PROVINCIA,
                              TELEFONO, EMAIL, IBAN, ESTADO, REGIMEN, FECHA_ALTA, FECHA_CREACION)
VALUES ('281234567890', '12345678A', 'Juan', 'García', 'Fernández',
        TO_DATE('15/03/1943', 'DD/MM/YYYY'), 'H',
        'Calle Alcalá, 100', 'Madrid', '28009', 'Madrid', '28',
        '91-555-1234', 'jgarcia@ejemplo.com', 'ES1234567890123456789012',
        'ALTA', 'GENERAL', TO_DATE('01/01/1965', 'DD/MM/YYYY'), SYSTIMESTAMP);

-- Afiliado 2: María López (con pensión de viudedad)
INSERT INTO GISS_AFILIADOS (NSS, NIF, NOMBRE, APELLIDO1, APELLIDO2, FECHA_NACIMIENTO, SEXO,
                              DOMICILIO, MUNICIPIO, CODIGO_POSTAL, PROVINCIA, CODIGO_PROVINCIA,
                              TELEFONO, EMAIL, IBAN, ESTADO, REGIMEN, FECHA_ALTA, FECHA_CREACION)
VALUES ('282345678901', '23456789B', 'María', 'López', 'Martínez',
        TO_DATE('22/08/1950', 'DD/MM/YYYY'), 'M',
        'Calle Gran Vía, 45', 'Madrid', '28013', 'Madrid', '28',
        '91-555-5678', 'mlopez@ejemplo.com', 'ES2345678901234567890123',
        'ALTA', 'GENERAL', TO_DATE('15/04/1968', 'DD/MM/YYYY'), SYSTIMESTAMP);

-- Afiliado 3: Pedro Sánchez (con pensión de invalidez)
INSERT INTO GISS_AFILIADOS (NSS, NIF, NOMBRE, APELLIDO1, APELLIDO2, FECHA_NACIMIENTO, SEXO,
                              DOMICILIO, MUNICIPIO, CODIGO_POSTAL, PROVINCIA, CODIGO_PROVINCIA,
                              TELEFONO, EMAIL, IBAN, ESTADO, REGIMEN, FECHA_ALTA, FECHA_CREACION)
VALUES ('083456789012', '34567890C', 'Pedro', 'Sánchez', 'González',
        TO_DATE('10/11/1965', 'DD/MM/YYYY'), 'H',
        'Calle Aragó, 200', 'Barcelona', '08011', 'Barcelona', '08',
        '93-555-9012', 'psanchez@ejemplo.com', 'ES3456789012345678901234',
        'ALTA', 'GENERAL', TO_DATE('01/09/1983', 'DD/MM/YYYY'), SYSTIMESTAMP);

-- Afiliado 4: Ana Jiménez (recientemente dado de baja por defunción - para prueba de viudedad)
INSERT INTO GISS_AFILIADOS (NSS, NIF, NOMBRE, APELLIDO1, APELLIDO2, FECHA_NACIMIENTO, SEXO,
                              DOMICILIO, MUNICIPIO, CODIGO_POSTAL, PROVINCIA, CODIGO_PROVINCIA,
                              ESTADO, REGIMEN, FECHA_ALTA, FECHA_BAJA, CAUSA_BAJA, FECHA_CREACION)
VALUES ('284567890123', '45678901D', 'Carlos', 'Jiménez', 'Ruiz',
        TO_DATE('03/05/1948', 'DD/MM/YYYY'), 'H',
        'Calle Velázquez, 89', 'Madrid', '28001', 'Madrid', '28',
        'BAJA_DEFUNCION', 'GENERAL',
        TO_DATE('01/03/1966', 'DD/MM/YYYY'),
        TO_DATE('15/01/2008', 'DD/MM/YYYY'), 'FALLECIMIENTO', SYSTIMESTAMP);

-- ============================================================================
-- PENSIONES DE PRUEBA
-- ============================================================================
-- Pensión aprobada para Juan García (jubilación)
INSERT INTO GISS_PENSIONES (ID_PENSION, NSS, TIPO_PENSION, ESTADO, IMPORTE_MENSUAL,
                              BASE_REGULADORA, PORCENTAJE_CONTRIBUTIVO, ANYOS_COTIZADOS,
                              MESES_COTIZADOS, FECHA_INICIO, FECHA_CREACION)
VALUES (SEQ_PENSIONES.NEXTVAL, '281234567890', 'JUBILACION', 'APROBADA',
        1245.67, 1505.27, 82.75, 43, 519,
        TO_DATE('01/04/2008', 'DD/MM/YYYY'), SYSTIMESTAMP);

-- Pensión de invalidez para Pedro Sánchez
INSERT INTO GISS_PENSIONES (ID_PENSION, NSS, TIPO_PENSION, ESTADO, IMPORTE_MENSUAL,
                              BASE_REGULADORA, PORCENTAJE_CONTRIBUTIVO, ANYOS_COTIZADOS,
                              MESES_COTIZADOS, FECHA_INICIO, FECHA_CREACION)
VALUES (SEQ_PENSIONES.NEXTVAL, '083456789012', 'INVALIDEZ', 'APROBADA',
        876.45, 1196.25, 73.27, 24, 293,
        TO_DATE('01/06/2007', 'DD/MM/YYYY'), SYSTIMESTAMP);

COMMIT;
