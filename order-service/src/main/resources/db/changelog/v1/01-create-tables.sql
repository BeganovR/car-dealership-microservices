--liquibase formatted sql

--changeset beganovr:01-order-create-users
CREATE TABLE users
(
    id          UUID PRIMARY KEY,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    removed     BOOLEAN                  NOT NULL DEFAULT FALSE,
    username    VARCHAR(255)             NOT NULL UNIQUE,
    password    VARCHAR(255),
    role        VARCHAR(50)              NOT NULL,
    keycloak_id UUID UNIQUE
);

--changeset beganovr:01-order-create-orders
CREATE TABLE orders
(
    id           UUID PRIMARY KEY,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    removed      BOOLEAN                  NOT NULL DEFAULT FALSE,
    order_type   VARCHAR(50)              NOT NULL,
    order_status VARCHAR(50)              NOT NULL,
    trace_id     UUID                     NOT NULL,
    client_id    UUID                     NOT NULL REFERENCES users (id),
    manager_id   UUID                     NOT NULL REFERENCES users (id),
    car_id       UUID                     NOT NULL
);

--changeset beganovr:01-order-create-test-drives
CREATE TABLE test_drive_requests
(
    id         UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    removed    BOOLEAN                  NOT NULL DEFAULT FALSE,
    client_id  UUID                     NOT NULL REFERENCES users (id),
    car_id     UUID                     NOT NULL,
    start_time TIMESTAMP                NOT NULL
);

--changeset beganovr:01-order-create-outbox
CREATE TABLE outbox_events
(
    id          UUID PRIMARY KEY,
    event_id    UUID         NOT NULL,
    aggregate_id UUID        NOT NULL,
    routing_key VARCHAR(255) NOT NULL,
    payload     TEXT         NOT NULL,
    trace_id    UUID         NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL
);

--changeset beganovr:01-order-create-processed-events
CREATE TABLE processed_events
(
    event_id UUID PRIMARY KEY
);
