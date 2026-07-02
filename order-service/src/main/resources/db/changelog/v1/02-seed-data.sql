--liquibase formatted sql

--changeset beganovr:02-order-seed-users
INSERT INTO users (id, created_at, updated_at, removed, username, password, role, keycloak_id)
VALUES ('00000000-0000-0000-0000-000000000001', NOW(), NOW(), FALSE, 'admin',     NULL, 'SYSTEM_ADMIN',    '9e425420-e1c0-403c-a390-54144226038e'),
       ('00000000-0000-0000-0000-000000000002', NOW(), NOW(), FALSE, 'manager1',  NULL, 'MANAGER',         '1514e680-e3ea-4c00-b468-f1d1d91a607d'),
       ('00000000-0000-0000-0000-000000000003', NOW(), NOW(), FALSE, 'warehouse1',NULL, 'WAREHOUSE_ADMIN', 'facdc9e0-fa58-4bcd-a127-eb28bca416ca'),
       ('00000000-0000-0000-0000-000000000004', NOW(), NOW(), FALSE, 'client1',   NULL, 'CLIENT',          'f8a36af3-f2d6-46ce-8cfd-9ac7075403dd');
