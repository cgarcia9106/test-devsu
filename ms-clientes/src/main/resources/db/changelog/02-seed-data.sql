--liquibase formatted sql

--changeset christiang:02-seed-personas
INSERT INTO persona (id, nombre, genero, edad, identificacion, direccion, telefono) VALUES
(1, 'Jose Lema',          'Masculino', 35, '1001', 'Otavalo sn y principal',   '098254785'),
(2, 'Marianela Montalvo', 'Femenino',  28, '1002', 'Amazonas y NNUU',          '097548965'),
(3, 'Juan Osorio',        'Masculino', 42, '1003', '13 junio y Equinoccial',   '098874587');

--changeset christiang:02-seed-clientes
INSERT INTO cliente (id, clienteid, contrasena, estado) VALUES
(1, 'joselema',   '1234', TRUE),
(2, 'marianelam', '5678', TRUE),
(3, 'juanosorio', '1245', TRUE);
