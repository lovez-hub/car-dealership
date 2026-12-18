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
INSERT INTO car (id, car_model_id, color, body_type, transmission_type, drive_type, power, volume, fuel_type, value,
                 available, for_test_drive, created_at, updated_at, removed)
VALUES ('d6e7f8a9-b0c1-2345-9012-456789012345', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'BLACK', 'SEDAN', 'AUTOMATIC',
        'REAR', 184, 2.0, 'PETROL', 3500000.00, true, false, NOW(), NOW(), false),
       ('e7f8a9b0-c1d2-3456-0123-567890123456', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890', 'WHITE', 'SEDAN', 'AUTOMATIC',
        'REAR', 184, 2.0, 'PETROL', 3600000.00, true, false, NOW(), NOW(), false),
       ('f8a9b0c1-d2e3-4567-1234-678901234567', 'b2c3d4e5-f6a7-8901-bcde-f12345678901', 'BLUE', 'SEDAN', 'AUTOMATIC',
        'REAR', 258, 2.0, 'PETROL', 4200000.00, true, true, NOW(), NOW(), false);

--changeset dev:21
INSERT INTO part (id, name, description, value, quantity, created_at, updated_at, removed)
VALUES ('09a0b1c2-d3e4-5678-2345-789012345678', 'Brake Pads', 'Front brake pads', 5000.00, 15, NOW(), NOW(), false),
       ('1ab1c2d3-e4f5-6789-3456-890123456789', 'Air Filter', 'Engine air filter', 1200.00, 30, NOW(), NOW(), false),
       ('2bc2d3e4-f5a6-7890-4567-901234567890', 'Oil Filter', 'Engine oil filter', 800.00, 25, NOW(), NOW(), false);

--changeset dev:22
INSERT INTO part_compatible_models (part_id, car_model_id)
VALUES ('09a0b1c2-d3e4-5678-2345-789012345678', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('09a0b1c2-d3e4-5678-2345-789012345678', 'b2c3d4e5-f6a7-8901-bcde-f12345678901'),
       ('1ab1c2d3-e4f5-6789-3456-890123456789', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('1ab1c2d3-e4f5-6789-3456-890123456789', 'b2c3d4e5-f6a7-8901-bcde-f12345678901'),
       ('2bc2d3e4-f5a6-7890-4567-901234567890', 'a1b2c3d4-e5f6-7890-abcd-ef1234567890'),
       ('2bc2d3e4-f5a6-7890-4567-901234567890', 'b2c3d4e5-f6a7-8901-bcde-f12345678901');
