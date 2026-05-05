CREATE TABLE dog_status (
    id    SMALLINT     PRIMARY KEY,
    code  VARCHAR(32)  NOT NULL UNIQUE,
    label VARCHAR(64)  NOT NULL
);

CREATE TABLE leaving_reason (
    id    SMALLINT     PRIMARY KEY,
    code  VARCHAR(32)  NOT NULL UNIQUE,
    label VARCHAR(64)  NOT NULL
);

CREATE TABLE supplier (
    id         UUID         PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    deleted_at TIMESTAMP    NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX ix_supplier_name ON supplier (name);

CREATE TABLE dog (
    id                        UUID         PRIMARY KEY,
    name                      VARCHAR(255) NOT NULL,
    breed                     VARCHAR(255) NOT NULL,
    supplier_id               UUID         NOT NULL REFERENCES supplier(id),
    badge_id                  VARCHAR(64)  NOT NULL,
    gender                    VARCHAR(16)  NOT NULL,
    birth_date                DATE         NOT NULL,
    date_acquired             DATE         NOT NULL,
    status_id                 SMALLINT     NOT NULL REFERENCES dog_status(id),
    leaving_date              DATE         NULL,
    leaving_reason_id         SMALLINT     NULL REFERENCES leaving_reason(id),
    kennelling_characteristic VARCHAR(1024) NULL,
    deleted_at                TIMESTAMP    NULL,
    created_at                TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX ix_dog_badge_id ON dog (badge_id);
CREATE INDEX ix_dog_supplier ON dog (supplier_id);
CREATE INDEX ix_dog_status   ON dog (status_id);
CREATE INDEX ix_dog_deleted  ON dog (deleted_at);
