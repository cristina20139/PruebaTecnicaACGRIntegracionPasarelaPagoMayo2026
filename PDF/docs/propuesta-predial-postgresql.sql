-- Propuesta SQL para CU-001
-- Motor seleccionado: PostgreSQL
-- Requerimiento: REQ-CF0F4263-8E00-4828-9E86-A17E7B70D09C

CREATE SCHEMA IF NOT EXISTS tol;

CREATE TABLE IF NOT EXISTS tol.contribuyentes (
    contribuyente_id BIGSERIAL PRIMARY KEY,
    codigo_catastral VARCHAR(30) NOT NULL,
    documento_identidad VARCHAR(20) NOT NULL,
    nombre_contribuyente VARCHAR(160) NOT NULL,
    correo_electronico VARCHAR(120),
    telefono VARCHAR(20),
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_contribuyentes_codigo_documento
        UNIQUE (codigo_catastral, documento_identidad)
);

CREATE TABLE IF NOT EXISTS tol.estado_cuenta (
    estado_cuenta_id BIGSERIAL PRIMARY KEY,
    contribuyente_id BIGINT NOT NULL,
    periodo_fiscal INTEGER NOT NULL,
    concepto VARCHAR(60) NOT NULL DEFAULT 'IMPUESTO PREDIAL',
    valor_facturado NUMERIC(14,2) NOT NULL CHECK (valor_facturado >= 0),
    valor_pagado NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (valor_pagado >= 0),
    fecha_vencimiento DATE NOT NULL,
    estado_registro VARCHAR(12) NOT NULL DEFAULT 'PENDIENTE',
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_estado_cuenta_contribuyente
        FOREIGN KEY (contribuyente_id)
        REFERENCES tol.contribuyentes (contribuyente_id),
    CONSTRAINT ck_estado_registro
        CHECK (estado_registro IN ('PENDIENTE', 'PAGADO', 'VENCIDO'))
);

CREATE INDEX IF NOT EXISTS ix_contribuyentes_codigo_documento
    ON tol.contribuyentes (codigo_catastral, documento_identidad);

CREATE INDEX IF NOT EXISTS ix_estado_cuenta_contribuyente
    ON tol.estado_cuenta (contribuyente_id);

CREATE INDEX IF NOT EXISTS ix_estado_cuenta_vencimiento
    ON tol.estado_cuenta (fecha_vencimiento);

INSERT INTO tol.contribuyentes (
    codigo_catastral,
    documento_identidad,
    nombre_contribuyente,
    correo_electronico,
    telefono
)
VALUES (
    '0102030405',
    '1234567890',
    'Carlos Andres Garcia',
    'carlos.garcia@example.com',
    '3001234567'
)
ON CONFLICT (codigo_catastral, documento_identidad) DO NOTHING;

INSERT INTO tol.estado_cuenta (
    contribuyente_id,
    periodo_fiscal,
    concepto,
    valor_facturado,
    valor_pagado,
    fecha_vencimiento,
    estado_registro
)
SELECT
    c.contribuyente_id,
    2025,
    'IMPUESTO PREDIAL',
    1800000.00,
    0.00,
    CURRENT_DATE - INTERVAL '30 days',
    'VENCIDO'
FROM tol.contribuyentes c
WHERE c.codigo_catastral = '0102030405'
  AND c.documento_identidad = '1234567890'
  AND NOT EXISTS (
      SELECT 1
      FROM tol.estado_cuenta ec
      WHERE ec.contribuyente_id = c.contribuyente_id
        AND ec.periodo_fiscal = 2025
  );

INSERT INTO tol.estado_cuenta (
    contribuyente_id,
    periodo_fiscal,
    concepto,
    valor_facturado,
    valor_pagado,
    fecha_vencimiento,
    estado_registro
)
SELECT
    c.contribuyente_id,
    2026,
    'IMPUESTO PREDIAL',
    950000.00,
    950000.00,
    CURRENT_DATE + INTERVAL '45 days',
    'PAGADO'
FROM tol.contribuyentes c
WHERE c.codigo_catastral = '0102030405'
  AND c.documento_identidad = '1234567890'
  AND NOT EXISTS (
      SELECT 1
      FROM tol.estado_cuenta ec
      WHERE ec.contribuyente_id = c.contribuyente_id
        AND ec.periodo_fiscal = 2026
  );

CREATE OR REPLACE PROCEDURE tol.sp_consultar_estado_cuenta_predial(
    IN p_codigo_catastral VARCHAR(30),
    IN p_documento_identidad VARCHAR(20),
    OUT p_nombre_contribuyente VARCHAR(160),
    OUT p_valor_deuda NUMERIC(14,2),
    OUT p_estado VARCHAR(10)
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_contribuyente_id BIGINT;
BEGIN
    IF COALESCE(BTRIM(p_codigo_catastral), '') = '' THEN
        RAISE EXCEPTION 'El codigo catastral es obligatorio';
    END IF;

    IF COALESCE(BTRIM(p_documento_identidad), '') = '' THEN
        RAISE EXCEPTION 'El documento de identidad es obligatorio';
    END IF;

    SELECT
        c.contribuyente_id,
        c.nombre_contribuyente
    INTO
        v_contribuyente_id,
        p_nombre_contribuyente
    FROM tol.contribuyentes c
    WHERE c.codigo_catastral = p_codigo_catastral
      AND c.documento_identidad = p_documento_identidad;

    IF v_contribuyente_id IS NULL THEN
        RAISE EXCEPTION 'Contribuyente no encontrado';
    END IF;

    SELECT
        COALESCE(SUM(GREATEST(ec.valor_facturado - ec.valor_pagado, 0)), 0),
        CASE
            WHEN COUNT(*) FILTER (
                WHERE GREATEST(ec.valor_facturado - ec.valor_pagado, 0) > 0
                  AND ec.fecha_vencimiento < CURRENT_DATE
            ) > 0 THEN 'EN MORA'
            ELSE 'AL DIA'
        END
    INTO
        p_valor_deuda,
        p_estado
    FROM tol.estado_cuenta ec
    WHERE ec.contribuyente_id = v_contribuyente_id;

    p_valor_deuda := COALESCE(p_valor_deuda, 0);
    p_estado := COALESCE(p_estado, 'AL DIA');
END;
$$;

-- Ejemplo de invocacion:
-- CALL tol.sp_consultar_estado_cuenta_predial(
--     '0102030405',
--     '1234567890',
--     NULL,
--     NULL,
--     NULL
-- );
