CREATE TABLE person (
    id        UUID         CONSTRAINT pk_person PRIMARY KEY,
    id_number VARCHAR(20)  NOT NULL, -- text, so leading zeros are kept
    name      VARCHAR(120) NOT NULL,
    gender    VARCHAR(10)  NOT NULL,
    age       INTEGER      NOT NULL,
    address   VARCHAR(255) NOT NULL,
    phone     VARCHAR(20)  NOT NULL,
    CONSTRAINT uk_person_id_number UNIQUE (id_number),
    CONSTRAINT ck_person_id_number CHECK (id_number ~ '^[0-9]{5,20}$'),
    CONSTRAINT ck_person_phone CHECK (phone ~ '^\+[1-9][0-9]{7,14}$'),
    CONSTRAINT ck_person_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    CONSTRAINT ck_person_age CHECK (age BETWEEN 0 AND 150)
);

CREATE TABLE customer (
    customer_id   UUID        CONSTRAINT pk_customer PRIMARY KEY,
    person_id     UUID        NOT NULL,
    password_hash VARCHAR(72) NOT NULL,
    status        VARCHAR(10) NOT NULL,
    CONSTRAINT uk_customer_person UNIQUE (person_id),
    CONSTRAINT fk_customer_person FOREIGN KEY (person_id) REFERENCES person (id),
    CONSTRAINT ck_customer_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
