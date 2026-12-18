--liquibase formatted sql

--changeset dev:15
INSERT INTO car_model (id, brand, name, value, created_at, updated_at, removed)
VALUES ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'BMW', '320i', 3500000.00, NOW(), NOW(), false),
       ('b2c3d4e5-f6a7-8901-bcde-f12345678901', 'BMW', '330i', 4200000.00, NOW(), NOW(), false);

--changeset dev:16
INSERT INTO car_model_required_nodes (car_model_id, node_type)
VALUES ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'WHEELS'),
       ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'TRANSMISSION'),
       ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'STEERING'),
       ('a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'INTERIOR'),
       ('b2c3d4e5-f6a7-8901-bcde-f12345678901', 'WHEELS'),
       ('b2c3d4e5-f6a7-8901-bcde-f12345678901', 'TRANSMISSION'),
       ('b2c3d4e5-f6a7-8901-bcde-f12345678901', 'STEERING'),
       ('b2c3d4e5-f6a7-8901-bcde-f12345678901', 'INTERIOR');

--changeset dev:17
INSERT INTO node_variant (id, name, node_type, value, is_default, created_at, updated_at, removed)
VALUES ('f6a7b8c9-d0e1-2345-f012-456789012345', '17'''' Standard', 'WHEELS', 0.00, true, NOW(), NOW(), false),
       ('a7b8c9d0-e1f2-3456-0123-567890123456', '19'''' M-Sport', 'WHEELS', 95000.00, false, NOW(), NOW(), false),
       ('b8c9d0e1-f2a3-4567-1234-678901234567', '18'''' Aero', 'WHEELS', 45000.00, false, NOW(), NOW(), false),
       ('c9d0e1f2-a3b4-5678-2345-789012345678', 'Автоматическая 8AT', 'TRANSMISSION', 0.00, true, NOW(), NOW(), false),
       ('d0e1f2a3-b4c5-6789-3456-890123456789', 'Механическая 6MT', 'TRANSMISSION', -30000.00, false, NOW(), NOW(),
        false),
       ('e1f2a3b4-c5d6-7890-4567-901234567890', 'Спортивный кожаный (Standard)', 'STEERING', 0.00, true, NOW(), NOW(),
        false),
       ('f2a3b4c5-d6e7-8901-5678-012345678901', 'M-Sport с подогревом', 'STEERING', 25000.00, false, NOW(), NOW(),
        false),
       ('a3b4c5d6-e7f8-9012-6789-123456789012', 'Тканевый Graphite', 'INTERIOR', 0.00, true, NOW(), NOW(), false),
       ('b4c5d6e7-f8a9-0123-7890-234567890123', 'Кожаный Dakota', 'INTERIOR', 110000.00, false, NOW(), NOW(), false),
       ('c5d6e7f8-a9b0-1234-8901-345678901234', 'Спортивный Performance', 'INTERIOR', 160000.00, false, NOW(), NOW(),
        false);

--changeset dev:18
INSERT INTO node_variant_compatible_models (node_variant_id, car_model_id)
VALUES ('f6a7b8c9-d0e1-2345-f012-456789012345', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('a7b8c9d0-e1f2-3456-0123-567890123456', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('a7b8c9d0-e1f2-3456-0123-567890123456', 'b2c3d4e5-f6a7-8901-bcde-f12345678901'),
       ('b8c9d0e1-f2a3-4567-1234-678901234567', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('b8c9d0e1-f2a3-4567-1234-678901234567', 'b2c3d4e5-f6a7-8901-bcde-f12345678901'),
       ('c9d0e1f2-a3b4-5678-2345-789012345678', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('c9d0e1f2-a3b4-5678-2345-789012345678', 'b2c3d4e5-f6a7-8901-bcde-f12345678901'),
       ('d0e1f2a3-b4c5-6789-3456-890123456789', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('d0e1f2a3-b4c5-6789-3456-890123456789', 'b2c3d4e5-f6a7-8901-bcde-f12345678901'),
       ('e1f2a3b4-c5d6-7890-4567-901234567890', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('e1f2a3b4-c5d6-7890-4567-901234567890', 'b2c3d4e5-f6a7-8901-bcde-f12345678901'),
       ('f2a3b4c5-d6e7-8901-5678-012345678901', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('f2a3b4c5-d6e7-8901-5678-012345678901', 'b2c3d4e5-f6a7-8901-bcde-f12345678901'),
       ('a3b4c5d6-e7f8-9012-6789-123456789012', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('b4c5d6e7-f8a9-0123-7890-234567890123', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('b4c5d6e7-f8a9-0123-7890-234567890123', 'b2c3d4e5-f6a7-8901-bcde-f12345678901'),
       ('c5d6e7f8-a9b0-1234-8901-345678901234', 'b2c3d4e5-f6a7-8901-bcde-f12345678901');

--changeset dev:19
INSERT INTO users (id, name, value, role, created_at, updated_at, removed)
VALUES ('c3d4e5f6-a7b8-9012-cdef-123456789012', 'Ivan Petrov', 'demo1@example.com', 'USER', NOW(), NOW(), false),
       ('d4e5f6a7-b8c9-0123-def0-234567890123', 'Anna Manager', 'demo2@example.com', 'MANAGER', NOW(), NOW(), false),
       ('e5f6a7b8-c9d0-1234-ef01-345678901234', 'Oleg Warehouse', 'demo3@example.com', 'WAREHOUSE_ADMIN', NOW(), NOW(),
        false);

