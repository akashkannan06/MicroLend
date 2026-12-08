-- V10__fr7_delinquency_management.sql

CREATE TABLE delinquency_records (
    delinquency_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL UNIQUE REFERENCES loans(loan_id),
    calculation_date DATE NOT NULL,
    days_past_due INTEGER NOT NULL,
    overdue_amount DECIMAL(15, 2) NOT NULL,
    outstanding_principal DECIMAL(15, 2) NOT NULL,
    accrued_interest DECIMAL(15, 2) NOT NULL,
    dpd_bucket VARCHAR(30) NOT NULL,
    npa_classification VARCHAR(30) NOT NULL,
    first_overdue_date DATE,
    last_payment_date DATE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

CREATE INDEX idx_delinquency_records_loan_id ON delinquency_records(loan_id);
CREATE INDEX idx_delinquency_records_dpd_bucket ON delinquency_records(dpd_bucket);
CREATE INDEX idx_delinquency_records_npa_classification ON delinquency_records(npa_classification);

CREATE TABLE write_off_requests (
    write_off_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL REFERENCES loans(loan_id),
    requested_by_id UUID NOT NULL REFERENCES users(id),
    approved_by_id UUID REFERENCES users(id),
    reason VARCHAR(500) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    approved_at TIMESTAMP
);

CREATE TABLE legal_notices (
    notice_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL REFERENCES loans(loan_id),
    generated_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    approved_by_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
