CREATE TABLE account (
    account_id      UUID           CONSTRAINT pk_account PRIMARY KEY,
    account_number  VARCHAR(20)    NOT NULL, -- text, so leading zeros are kept
    type            VARCHAR(10)    NOT NULL,
    initial_balance NUMERIC(19, 2) NOT NULL,
    balance         NUMERIC(19, 2) NOT NULL, -- current; movements change it
    status          VARCHAR(10)    NOT NULL,
    customer_id     UUID           NOT NULL,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT now(), -- when it was opened; set by the database
    CONSTRAINT uk_account_number UNIQUE (account_number),
    -- A customer with accounts cannot be deleted
    CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
    CONSTRAINT ck_account_number CHECK (account_number ~ '^[0-9]{6,20}$'),
    CONSTRAINT ck_account_type CHECK (type IN ('SAVINGS', 'CHECKING')),
    CONSTRAINT ck_account_initial_balance CHECK (initial_balance >= 0),
    CONSTRAINT ck_account_balance CHECK (balance >= 0),
    CONSTRAINT ck_account_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

CREATE INDEX ix_account_customer ON account (customer_id);

CREATE TABLE movement (
    movement_id UUID           CONSTRAINT pk_movement PRIMARY KEY,
    account_id  UUID           NOT NULL,
    created_at  TIMESTAMPTZ    NOT NULL,
    type        VARCHAR(10)    NOT NULL,
    amount      NUMERIC(19, 2) NOT NULL, -- negative for a withdrawal
    balance     NUMERIC(19, 2) NOT NULL, -- of the account, after this movement
    CONSTRAINT fk_movement_account FOREIGN KEY (account_id) REFERENCES account (account_id),
    CONSTRAINT ck_movement_type CHECK (
        (type = 'DEPOSIT' AND amount > 0) OR (type = 'WITHDRAWAL' AND amount < 0)),
    CONSTRAINT ck_movement_balance CHECK (balance >= 0)
);

CREATE INDEX ix_movement_account_created ON movement (account_id, created_at);
