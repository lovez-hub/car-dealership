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
CREATE TABLE users
(
    id    UUID PRIMARY KEY,
    name  VARCHAR(255) NOT NULL,
    value VARCHAR(255) NOT NULL,
    role  VARCHAR(50)  NOT NULL
);

--changeset dev:4
CREATE TABLE node_variant
(
    id         UUID PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    node_type  VARCHAR(50)  NOT NULL,
    value      NUMERIC(19, 2),
    is_default BOOLEAN      NOT NULL DEFAULT FALSE
);

--changeset dev:5
CREATE TABLE node_variant_compatible_models
(
    node_variant_id UUID NOT NULL REFERENCES node_variant (id),
    car_model_id    UUID NOT NULL,
    PRIMARY KEY (node_variant_id, car_model_id)
);

--changeset dev:6
CREATE TABLE car_configuration
(
    id           UUID PRIMARY KEY,
    car_model_id UUID NOT NULL REFERENCES car_model (id)
);

--changeset dev:7
CREATE TABLE car_configuration_nodes
(
    car_configuration_id UUID        NOT NULL REFERENCES car_configuration (id),
    node_variant_id      UUID        NOT NULL REFERENCES node_variant (id),
    node_type            VARCHAR(50) NOT NULL,
    PRIMARY KEY (car_configuration_id, node_type)
);

--changeset dev:8
CREATE TABLE custom_order
(
    id               UUID PRIMARY KEY,
    client_id        UUID        NOT NULL REFERENCES users (id),
    manager_id       UUID        NOT NULL REFERENCES users (id),
    car_model_id     UUID        NOT NULL REFERENCES car_model (id),
    configuration_id UUID        NOT NULL REFERENCES car_configuration (id),
    created_at       TIMESTAMPTZ NOT NULL,
    status           VARCHAR(50) NOT NULL
);

--changeset dev:9
-- car_id — UUID без FK, car живёт в storage-service
CREATE TABLE stock_order
(
    id         UUID PRIMARY KEY,
    client_id  UUID        NOT NULL REFERENCES users (id),
    manager_id UUID        NOT NULL REFERENCES users (id),
    car_id     UUID        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    status     VARCHAR(50) NOT NULL
);

--changeset dev:10
-- car_id — UUID без FK, car живёт в storage-service
CREATE TABLE test_drive_request
(
    id        UUID PRIMARY KEY,
    client_id UUID        NOT NULL REFERENCES users (id),
    car_id    UUID        NOT NULL,
    date_time TIMESTAMPTZ NOT NULL
);
