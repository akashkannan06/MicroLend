CREATE TABLE accounts (
    account_id UUID PRIMARY KEY,
    account_code VARCHAR(20) NOT NULL UNIQUE,
    account_name VARCHAR(100) NOT NULL,
    account_type VARCHAR(50) NOT NULL
);

CREATE TABLE journal_entries (
    entry_id UUID PRIMARY KEY,
    entry_date DATE NOT NULL,
    reference_type VARCHAR(50) NOT NULL,
    reference_id UUID,
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE journal_entry_lines (
    line_id UUID PRIMARY KEY,
    journal_entry_id UUID NOT NULL,
    account_id UUID NOT NULL,
    debit_amount NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    credit_amount NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_jel_journal_entry FOREIGN KEY (journal_entry_id) REFERENCES journal_entries(entry_id),
    CONSTRAINT fk_jel_account FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

CREATE INDEX idx_jel_journal_entry_id ON journal_entry_lines(journal_entry_id);
CREATE INDEX idx_jel_account_id ON journal_entry_lines(account_id);
CREATE INDEX idx_je_reference_id ON journal_entries(reference_id);
