--liquibase formatted sql

--changeset christiang:02-seed-cuentas
-- Use case 2: initial accounts
INSERT INTO cuenta (id, numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id) VALUES
(1, '478758', 'Ahorros',   2000, TRUE, 1),
(2, '225487', 'Corriente',  100, TRUE, 2),
(3, '495878', 'Ahorros',      0, TRUE, 3),
(4, '496825', 'Ahorros',    540, TRUE, 2);
-- Use case 3: new Corriente account for Jose Lema
INSERT INTO cuenta (id, numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id) VALUES
(5, '585545', 'Corriente', 1000, TRUE, 1);

--changeset christiang:02-seed-movimientos
-- Use case 4: movements
INSERT INTO movimiento (id, fecha, tipo_movimiento, valor, saldo, cuenta_id) VALUES
(1, '2022-02-08 09:00:00', 'Retiro',   -575, 1425, 1),
(2, '2022-02-10 11:30:00', 'Deposito',  600,  700, 2),
(3, '2022-02-10 12:00:00', 'Deposito',  150,  150, 3),
(4, '2022-02-08 09:00:00', 'Retiro',   -540,    0, 4);
