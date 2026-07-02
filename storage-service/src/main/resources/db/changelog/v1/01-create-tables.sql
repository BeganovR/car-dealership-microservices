--liquibase formatted sql

--changeset beganovr:01-storage-create-components
CREATE TABLE components
(
    id         UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    removed    BOOLEAN                  NOT NULL DEFAULT FALSE,
    type       VARCHAR(50)              NOT NULL,
    name       VARCHAR(255)             NOT NULL,
    price      NUMERIC(19, 2)           NOT NULL
);

--changeset beganovr:01-storage-create-component-models
CREATE TABLE component_models
(
    component_id UUID         NOT NULL REFERENCES components (id),
    brand        VARCHAR(255) NOT NULL,
    model_name   VARCHAR(255) NOT NULL,
    PRIMARY KEY (component_id, brand, model_name)
);

--changeset beganovr:01-storage-create-cars
CREATE TABLE cars
(
    id                       UUID PRIMARY KEY,
    created_at               TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at               TIMESTAMP WITH TIME ZONE NOT NULL,
    removed                  BOOLEAN                  NOT NULL DEFAULT FALSE,
    status                   VARCHAR(50)              NOT NULL,
    brand                    VARCHAR(255)             NOT NULL,
    model                    VARCHAR(255)             NOT NULL,
    body                     VARCHAR(50)              NOT NULL,
    drive                    VARCHAR(50)              NOT NULL,
    color                    VARCHAR(50)              NOT NULL,
    transmission_type        VARCHAR(50)              NOT NULL,
    price                    NUMERIC(19, 2)           NOT NULL,
    available_for_test_drive BOOLEAN                  NOT NULL DEFAULT FALSE,
    engine_name              VARCHAR(255),
    engine_fuel_type         VARCHAR(50),
    engine_horse_power       INTEGER,
    engine_volume            DOUBLE PRECISION,
    wheels_id                UUID REFERENCES components (id),
    transmission_id          UUID REFERENCES components (id),
    steering_id              UUID REFERENCES components (id),
    interior_id              UUID REFERENCES components (id)
);

--changeset beganovr:01-storage-create-car-optional-components
CREATE TABLE car_optional_components
(
    car_id              UUID         NOT NULL REFERENCES cars (id),
    component_id        UUID         NOT NULL REFERENCES components (id),
    component_type_name VARCHAR(50)  NOT NULL,
    PRIMARY KEY (car_id, component_type_name)
);

--changeset beganovr:01-storage-create-assembly-orders
CREATE TABLE assembly_orders
(
    id                UUID PRIMARY KEY,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    removed           BOOLEAN                  NOT NULL DEFAULT FALSE,
    source_order_id   UUID                     NOT NULL,
    source_order_type VARCHAR(50)              NOT NULL,
    car_id            UUID                     NOT NULL,
    status            VARCHAR(50)              NOT NULL,
    employee_id       UUID,
    trace_id          UUID                     NOT NULL,
    fail_reason       TEXT
);

--changeset beganovr:01-storage-create-outbox
CREATE TABLE outbox_events
(
    id           UUID PRIMARY KEY,
    event_id     UUID         NOT NULL,
    aggregate_id UUID         NOT NULL,
    routing_key  VARCHAR(255) NOT NULL,
    payload      TEXT         NOT NULL,
    trace_id     UUID         NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL
);

--changeset beganovr:01-storage-create-processed-events
CREATE TABLE processed_events
(
    event_id UUID PRIMARY KEY
);
