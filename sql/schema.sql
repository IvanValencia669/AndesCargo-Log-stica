-- =====================================================================
-- AndesCargo Logística - Base de datos (MySQL 8 / MariaDB)
-- Crea la base de datos andescargo_db, sus tablas y datos iniciales.
-- =====================================================================

DROP DATABASE IF EXISTS andescargo_db;
CREATE DATABASE andescargo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE andescargo_db;

-- Catálogo de tipos de despacho (discriminador de herencia)
CREATE TABLE tipo_despacho (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_despacho PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_despacho_descripcion UNIQUE (descripcion)
) ENGINE=InnoDB;

-- Clientes registrados (C4)
-- Un cliente puede tener asociados varios despachos (1:N).
CREATE TABLE cliente (
    id               INT           NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(12)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    telefono         VARCHAR(9)    NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uq_cliente_rut UNIQUE (rut)
) ENGINE=InnoDB;

-- Despachos registrados (C1, C5, C6).
-- plazo_max_horas y seguro_carga_fragil se usan solo para despachos exprés (id_tipo = 1);
-- temperatura_requerida y monitoreo_termico_activo se usan solo para despachos refrigerados (id_tipo = 2).
CREATE TABLE despacho (
    id                        INT           NOT NULL AUTO_INCREMENT,
    codigo                    VARCHAR(8)    NOT NULL,
    id_tipo                   INT           NOT NULL,
    id_cliente                INT           NOT NULL,
    descripcion_carga         VARCHAR(200)  NOT NULL,
    ciudad_destino            VARCHAR(80)   NOT NULL,
    peso_kg                   DECIMAL(5,2)  NOT NULL,
    estado                    VARCHAR(15)   NOT NULL DEFAULT 'Registrado',
    plazo_max_horas           INT           NULL,
    seguro_carga_fragil       BOOLEAN       NULL,
    temperatura_requerida     DECIMAL(4,1)  NULL,
    monitoreo_termico_activo  BOOLEAN       NULL,
    CONSTRAINT pk_despacho PRIMARY KEY (id),
    CONSTRAINT uq_despacho_codigo UNIQUE (codigo),
    CONSTRAINT fk_despacho_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_despacho (id_tipo),
    CONSTRAINT fk_despacho_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT ck_despacho_peso CHECK (peso_kg BETWEEN 1.00 AND 500.00),
    CONSTRAINT ck_despacho_estado CHECK (estado IN ('Registrado', 'En tránsito', 'Entregado')),
    CONSTRAINT ck_despacho_coherencia CHECK (
        (
            id_tipo = 1
            AND plazo_max_horas BETWEEN 2 AND 48
            AND seguro_carga_fragil IN (0, 1)
            AND temperatura_requerida IS NULL
            AND monitoreo_termico_activo IS NULL
        )
        OR
        (
            id_tipo = 2
            AND temperatura_requerida BETWEEN -20.0 AND 10.0
            AND monitoreo_termico_activo IN (0, 1)
            AND plazo_max_horas IS NULL
            AND seguro_carga_fragil IS NULL
        )
    )
) ENGINE=InnoDB;

-- Datos iniciales obligatorios del catálogo
INSERT INTO tipo_despacho (id_tipo, descripcion) VALUES (1, 'Despacho Exprés');
INSERT INTO tipo_despacho (id_tipo, descripcion) VALUES (2, 'Despacho Refrigerado');
