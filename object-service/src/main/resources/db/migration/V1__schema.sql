-- Схема object-service: объекты реестра и справочники для фильтров

CREATE TABLE source (
    id   BIGINT       PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE employee (
    id        BIGINT       PRIMARY KEY,
    full_name VARCHAR(200) NOT NULL
);

CREATE TABLE customer_journey (
    id   BIGINT       PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE process (
    id                  BIGINT       PRIMARY KEY,
    code                VARCHAR(20)  NOT NULL UNIQUE,
    name                VARCHAR(200) NOT NULL,
    customer_journey_id BIGINT       NOT NULL REFERENCES customer_journey (id)
);

CREATE TABLE scenario (
    id   BIGINT       PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE object (
    id           BIGINT       PRIMARY KEY,
    code         VARCHAR(20)  NOT NULL UNIQUE,
    name         VARCHAR(300) NOT NULL,
    status       VARCHAR(20)  NOT NULL
        CHECK (status IN ('NEW', 'IN_PROGRESS', 'UNDER_REVIEW', 'APPROVED', 'IMPLEMENTED', 'REJECTED')),
    rating_total INTEGER      NOT NULL DEFAULT 0,
    rating_my    INTEGER      NOT NULL DEFAULT 0,
    created_at   TIMESTAMP    NOT NULL,
    source_id    BIGINT       NOT NULL REFERENCES source (id),
    creator_id   BIGINT       NOT NULL REFERENCES employee (id),
    owner_id     BIGINT       NOT NULL REFERENCES employee (id),
    process_id   BIGINT       NOT NULL REFERENCES process (id),
    scenario_id  BIGINT       NOT NULL REFERENCES scenario (id),
    problem      TEXT         NOT NULL,
    root_cause   TEXT         NOT NULL,
    solution     TEXT         NOT NULL,
    effect       TEXT         NOT NULL
);

CREATE INDEX idx_object_created_at ON object (created_at);
CREATE INDEX idx_object_source_id ON object (source_id);
CREATE INDEX idx_object_process_id ON object (process_id);
