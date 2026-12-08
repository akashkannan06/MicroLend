-- V11__fr7_missing_requirements.sql

CREATE TABLE ews_scores (
    ews_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL REFERENCES loans(loan_id),
    dpd_trend_score INTEGER NOT NULL,
    payment_irregularity_score INTEGER NOT NULL,
    bureau_alert_score INTEGER NOT NULL,
    total_score INTEGER NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    calculated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE recovery_action_plans (
    plan_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL REFERENCES loans(loan_id),
    assigned_officer_id UUID NOT NULL REFERENCES users(id),
    action_plan_date DATE NOT NULL,
    strategy VARCHAR(100) NOT NULL,
    follow_up_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    remarks TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Note: In V10, legal_notices has: notice_id, loan_id, notice_date, generated_by_id, status (GENERATED, SERVED, CLOSED).
-- The SRS requires an approval gate. We will add approval_status, approved_by, and approved_at.
ALTER TABLE legal_notices ADD COLUMN approval_status VARCHAR(20) DEFAULT 'REQUESTED';
ALTER TABLE legal_notices ADD COLUMN approved_at TIMESTAMP;

CREATE TABLE write_off_recoveries (
    recovery_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL REFERENCES loans(loan_id),
    recovery_amount DECIMAL(15,2) NOT NULL,
    recovery_date DATE NOT NULL,
    payment_mode VARCHAR(20) NOT NULL,
    reference_number VARCHAR(50),
    recorded_by_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE restructuring_requests (
    request_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL REFERENCES loans(loan_id),
    hardship_reason TEXT NOT NULL,
    requested_by_id UUID NOT NULL REFERENCES users(id),
    status VARCHAR(20) NOT NULL,
    approved_by_id UUID REFERENCES users(id),
    approved_at TIMESTAMP,
    revised_tenure_months INTEGER,
    effective_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
