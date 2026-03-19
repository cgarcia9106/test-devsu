-- =============================================================
--  BaseDatos.sql
--  Banking Microservices — PostgreSQL Schema
--  Two logical databases: db_clientes  |  db_cuentas
-- =============================================================

-- -------------------------------------------------------------
-- DATABASE 1 — ms-clientes  (Persona / Cliente)
-- -------------------------------------------------------------

\connect db_clientes;

-- Persona (base table — JPA JOINED inheritance)
CREATE TABLE persona (
    id          BIGSERIAL       PRIMARY KEY,
    nombre      VARCHAR(100)    NOT NULL,
    genero      VARCHAR(20),
    edad        INTEGER,
    identificacion VARCHAR(20)  NOT NULL UNIQUE,
    direccion   VARCHAR(200),
    telefono    VARCHAR(20)
);

-- Cliente extends Persona
CREATE TABLE cliente (
    id          BIGINT          PRIMARY KEY REFERENCES persona(id) ON DELETE CASCADE,
    clienteid   VARCHAR(50)     NOT NULL UNIQUE,
    contrasena  VARCHAR(255)    NOT NULL,
    estado      BOOLEAN         NOT NULL DEFAULT TRUE
);

-- Index on clienteid for fast lookup
CREATE INDEX idx_cliente_clienteid ON cliente(clienteid);

-- Seed data — Caso de Uso 1
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono)
VALUES
    ('Jose Lema',          'Masculino', 35, '1001',  'Otavalo sn y principal',  '098254785'),
    ('Marianela Montalvo', 'Femenino',  28, '1002',  'Amazonas y NNUU',         '097548965'),
    ('Juan Osorio',        'Masculino', 42, '1003',  '13 junio y Equinoccial',  '098874587');

INSERT INTO cliente (id, clienteid, contrasena, estado)
VALUES
    (1, 'joselema',   '1234', TRUE),
    (2, 'marianelam', '5678', TRUE),
    (3, 'juanosorio', '1245', TRUE);


-- -------------------------------------------------------------
-- DATABASE 2 — ms-cuentas  (Cuenta / Movimiento)
-- -------------------------------------------------------------

\connect db_cuentas;

CREATE TYPE tipo_cuenta AS ENUM ('Ahorros', 'Corriente');

CREATE TABLE cuenta (
    id              BIGSERIAL       PRIMARY KEY,
    numero_cuenta   VARCHAR(20)     NOT NULL UNIQUE,
    tipo_cuenta     tipo_cuenta     NOT NULL,
    saldo_inicial   NUMERIC(15,2)   NOT NULL DEFAULT 0,
    estado          BOOLEAN         NOT NULL DEFAULT TRUE,
    cliente_id      BIGINT          NOT NULL   -- FK resolved via REST to ms-clientes
);

CREATE INDEX idx_cuenta_numero   ON cuenta(numero_cuenta);
CREATE INDEX idx_cuenta_cliente  ON cuenta(cliente_id);

-- Movimiento
CREATE TABLE movimiento (
    id                  BIGSERIAL       PRIMARY KEY,
    fecha               TIMESTAMP       NOT NULL DEFAULT NOW(),
    tipo_movimiento     VARCHAR(20)     NOT NULL CHECK (tipo_movimiento IN ('Deposito','Retiro')),
    valor               NUMERIC(15,2)   NOT NULL,  -- positive = Deposito, negative = Retiro
    saldo               NUMERIC(15,2)   NOT NULL,  -- running balance after this movement
    cuenta_id           BIGINT          NOT NULL REFERENCES cuenta(id) ON DELETE CASCADE
);

CREATE INDEX idx_movimiento_cuenta ON movimiento(cuenta_id);
CREATE INDEX idx_movimiento_fecha  ON movimiento(fecha);

-- Seed data — Caso de Uso 2: Cuentas iniciales
INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id)
VALUES
    ('478758', 'Ahorros',   2000, TRUE, 1),  -- Jose Lema
    ('225487', 'Corriente', 100,  TRUE, 2),  -- Marianela Montalvo
    ('495878', 'Ahorros',   0,    TRUE, 3),  -- Juan Osorio
    ('496825', 'Ahorros',   540,  TRUE, 2);  -- Marianela Montalvo

-- Caso de Uso 3: Nueva cuenta Corriente para Jose Lema
INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id)
VALUES
    ('585545', 'Corriente', 1000, TRUE, 1);  -- Jose Lema

-- Caso de Uso 4: Movimientos
--   478758 Ahorros  2000 → Retiro  575  → saldo 1425
--   225487 Corriente 100 → Deposito 600 → saldo 700
--   495878 Ahorros    0 → Deposito 150  → saldo 150
--   496825 Ahorros  540 → Retiro   540  → saldo 0

INSERT INTO movimiento (fecha, tipo_movimiento, valor, saldo, cuenta_id)
VALUES
    ('2022-02-08 10:00:00', 'Retiro',   -575, 1425, 1),
    ('2022-02-10 11:30:00', 'Deposito',  600,  700, 2),
    ('2022-02-10 12:00:00', 'Deposito',  150,  150, 3),
    ('2022-02-08 09:00:00', 'Retiro',   -540,    0, 4);
