--liquibase formatted sql

--changeset dev:21
CREATE TABLE user_identity
(
    id      UUID PRIMARY KEY,
    user_id UUID         NOT NULL REFERENCES users (id),
    issuer  VARCHAR(512) NOT NULL,
    sub     UUID         NOT NULL,
    UNIQUE (issuer, sub)
);
