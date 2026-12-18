--liquibase formatted sql

--changeset dev:1
CREATE TABLE car_model
(
    id    UUID PRIMARY KEY,
    brand VARCHAR(100) NOT NULL,
    name  VARCHAR(100) NOT NULL,
    value NUMERIC(19, 2)
);

--changeset dev:2
CREATE TABLE car_model_required_nodes
(
    car_model_id UUID        NOT NULL REFERENCES car_model (id),
    node_type    VARCHAR(50) NOT NULL,
    PRIMARY KEY (car_model_id, node_type)
);

--changeset dev:3
CREATE TABLE car
(
    id                UUID PRIMARY KEY,
    car_model_id      UUID             NOT NULL REFERENCES car_model (id),
    color             VARCHAR(50)      NOT NULL,
    body_type         VARCHAR(50)      NOT NULL,
    transmission_type VARCHAR(50)      NOT NULL,
    drive_type        VARCHAR(50)      NOT NULL,
    power             INTEGER          NOT NULL,
    volume            DOUBLE PRECISION NOT NULL,
    fuel_type         VARCHAR(50)      NOT NULL,
    value             NUMERIC(19, 2),
    available         BOOLEAN          NOT NULL DEFAULT TRUE,
    for_test_drive    BOOLEAN          NOT NULL DEFAULT FALSE
);

--changeset dev:4
CREATE TABLE part
(
    id          UUID PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    value       NUMERIC(19, 2),
    quantity    INTEGER      NOT NULL DEFAULT 0
);

--changeset dev:5
CREATE TABLE part_compatible_models
(
    part_id      UUID NOT NULL REFERENCES part (id),
    car_model_id UUID NOT NULL,
    PRIMARY KEY (part_id, car_model_id)
);
