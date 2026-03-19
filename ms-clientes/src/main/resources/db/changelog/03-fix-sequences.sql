--liquibase formatted sql

--changeset christiang:03-fix-sequences
SELECT setval(pg_get_serial_sequence('persona', 'id'), (SELECT MAX(id) FROM persona));
