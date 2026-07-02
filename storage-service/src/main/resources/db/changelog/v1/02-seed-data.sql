--liquibase formatted sql

--changeset beganovr:02-storage-seed-components
INSERT INTO components (id, created_at, updated_at, removed, type, name, price)
VALUES ('a1000000-0000-0000-0000-000000000001', NOW(), NOW(), FALSE, 'WHEELS', 'Стандартные диски R17', 50000.00),
       ('a1000000-0000-0000-0000-000000000002', NOW(), NOW(), FALSE, 'TRANSMISSION', 'АКПП 8-ступенчатая', 120000.00),
       ('a1000000-0000-0000-0000-000000000003', NOW(), NOW(), FALSE, 'STEERING_WHEEL', 'Руль с подогревом', 15000.00),
       ('a1000000-0000-0000-0000-000000000004', NOW(), NOW(), FALSE, 'INTERIOR', 'Кожаный салон', 80000.00);

--changeset beganovr:02-storage-seed-component-models
INSERT INTO component_models (component_id, brand, model_name)
VALUES ('a1000000-0000-0000-0000-000000000001', 'Toyota', 'Camry'),
       ('a1000000-0000-0000-0000-000000000001', 'Toyota', 'Corolla'),
       ('a1000000-0000-0000-0000-000000000002', 'Toyota', 'Camry'),
       ('a1000000-0000-0000-0000-000000000002', 'Toyota', 'Corolla'),
       ('a1000000-0000-0000-0000-000000000003', 'Toyota', 'Camry'),
       ('a1000000-0000-0000-0000-000000000003', 'Toyota', 'Corolla'),
       ('a1000000-0000-0000-0000-000000000004', 'Toyota', 'Camry'),
       ('a1000000-0000-0000-0000-000000000004', 'Toyota', 'Corolla');

--changeset beganovr:02-storage-seed-cars
INSERT INTO cars (id, created_at, updated_at, removed, status, brand, model, body, drive, color,
                  transmission_type, price, available_for_test_drive,
                  engine_name, engine_fuel_type, engine_horse_power, engine_volume,
                  wheels_id, transmission_id, steering_id, interior_id)
VALUES ('b1000000-0000-0000-0000-000000000001', NOW(), NOW(), FALSE, 'AVAILABLE', 'Toyota', 'Camry',
        'SEDAN', 'FRONT', 'WHITE', 'AUTOMATIC', 2500000.00, TRUE,
        '2.5 VVT-i', 'GASOLINE', 181, 2.5,
        'a1000000-0000-0000-0000-000000000001',
        'a1000000-0000-0000-0000-000000000002',
        'a1000000-0000-0000-0000-000000000003',
        'a1000000-0000-0000-0000-000000000004'),
       ('b1000000-0000-0000-0000-000000000002', NOW(), NOW(), FALSE, 'AVAILABLE', 'Toyota', 'Corolla',
        'SEDAN', 'FRONT', 'BLACK', 'MECHANICAL', 1800000.00, FALSE,
        '1.6 Dual VVT-i', 'GASOLINE', 122, 1.6,
        'a1000000-0000-0000-0000-000000000001',
        'a1000000-0000-0000-0000-000000000002',
        'a1000000-0000-0000-0000-000000000003',
        'a1000000-0000-0000-0000-000000000004');
