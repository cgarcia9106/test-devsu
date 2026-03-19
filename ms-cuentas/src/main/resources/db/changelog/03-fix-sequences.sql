--liquibase formatted sql

--changeset christiang:03-fix-sequences
SELECT setval(pg_get_serial_sequence('cuenta', 'id'), (SELECT MAX(id) FROM cuenta));
SELECT setval(pg_get_serial_sequence('movimiento', 'id'), (SELECT MAX(id) FROM movimiento));
