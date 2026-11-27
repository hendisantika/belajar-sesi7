-- Sesi 4: Journal Entry
CREATE TABLE journal_entry
(
    id          BIGSERIAL PRIMARY KEY,
    number      VARCHAR(30) NOT NULL,
    entry_date  DATE        NOT NULL,
    description VARCHAR(255),
    status      VARCHAR(20) NOT NULL,
    approved_by VARCHAR(50),
    posted_by   VARCHAR(50),
    posted_at   TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_journal_entry_number UNIQUE (number),
    CONSTRAINT ck_journal_entry_status CHECK (status IN ('DRAFT', 'APPROVED', 'POSTED'))
);

CREATE TABLE journal_line
(
    id         BIGSERIAL PRIMARY KEY,
    journal_id BIGINT         NOT NULL REFERENCES journal_entry (id) ON DELETE CASCADE,
    account_id BIGINT         NOT NULL REFERENCES account (id),
    debit      NUMERIC(19, 2) NOT NULL DEFAULT 0,
    credit     NUMERIC(19, 2) NOT NULL DEFAULT 0,
    CONSTRAINT ck_journal_line_amount CHECK (debit >= 0 AND credit >= 0)
);
CREATE INDEX idx_journal_line_journal ON journal_line (journal_id);

-- Sesi 5: General Ledger + idempotency posting
CREATE TABLE ledger_entry
(
    id          BIGSERIAL PRIMARY KEY,
    journal_id  BIGINT         NOT NULL REFERENCES journal_entry (id),
    account_id  BIGINT         NOT NULL REFERENCES account (id),
    entry_date  DATE           NOT NULL,
    description VARCHAR(255),
    debit       NUMERIC(19, 2) NOT NULL DEFAULT 0,
    credit      NUMERIC(19, 2) NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_ledger_entry_account_date ON ledger_entry (account_id, entry_date);
CREATE INDEX idx_ledger_entry_journal ON ledger_entry (journal_id);

CREATE TABLE idempotency_key
(
    idem_key   VARCHAR(100) PRIMARY KEY,
    journal_id BIGINT      NOT NULL REFERENCES journal_entry (id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Sesi 6: Period closing
CREATE TABLE accounting_period
(
    id        BIGSERIAL PRIMARY KEY,
    period    VARCHAR(7)  NOT NULL,
    locked    BOOLEAN     NOT NULL DEFAULT FALSE,
    locked_by VARCHAR(50),
    locked_at TIMESTAMPTZ,
    CONSTRAINT uk_accounting_period UNIQUE (period)
);
