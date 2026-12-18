--liquibase formatted sql

--changeset dev:23
CREATE TABLE assembly_order
(
    id              UUID PRIMARY KEY,
    source_order_id UUID         NOT NULL,
    order_type      VARCHAR(50)  NOT NULL,
    car_id          UUID,
    car_model_id    UUID,
    status          VARCHAR(50)  NOT NULL DEFAULT 'CREATED',
    assignee_id     UUID,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    removed         BOOLEAN      NOT NULL DEFAULT FALSE,
    UNIQUE (source_order_id)
);

--changeset dev:24
CREATE TABLE assembly_order_required_parts
(
    assembly_order_id UUID        NOT NULL REFERENCES assembly_order (id),
    part_id           UUID        NOT NULL REFERENCES part (id),
    PRIMARY KEY (assembly_order_id, part_id)
);
