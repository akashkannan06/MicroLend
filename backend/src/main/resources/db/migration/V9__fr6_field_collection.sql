-- FR6: Field Collection and Daily Operations

CREATE TABLE collection_plans (
    plan_id UUID PRIMARY KEY,
    officer_id UUID NOT NULL,
    loan_id UUID NOT NULL,
    emi_id UUID NOT NULL,
    collection_date DATE NOT NULL,
    expected_amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cp_officer FOREIGN KEY (officer_id) REFERENCES users(id),
    CONSTRAINT fk_cp_loan FOREIGN KEY (loan_id) REFERENCES loans(loan_id),
    CONSTRAINT fk_cp_emi FOREIGN KEY (emi_id) REFERENCES emi_schedule(emi_id),
    CONSTRAINT uq_cp_emi UNIQUE (emi_id)
);

CREATE TABLE field_visits (
    visit_id UUID PRIMARY KEY,
    officer_id UUID NOT NULL,
    borrower_id UUID,
    group_id UUID,
    visit_date DATE NOT NULL,
    purpose VARCHAR(100) NOT NULL,
    gps_lat DECIMAL(10,6),
    gps_lng DECIMAL(10,6),
    status VARCHAR(20) NOT NULL DEFAULT 'PLANNED',
    notes TEXT,
    outcome VARCHAR(50),
    next_action_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fv_officer FOREIGN KEY (officer_id) REFERENCES users(id),
    CONSTRAINT fk_fv_borrower FOREIGN KEY (borrower_id) REFERENCES borrowers(borrower_id),
    CONSTRAINT fk_fv_group FOREIGN KEY (group_id) REFERENCES loan_groups(group_id),
    CHECK (borrower_id IS NOT NULL OR group_id IS NOT NULL)
);

CREATE TABLE cash_reconciliations (
    reconciliation_id UUID PRIMARY KEY,
    officer_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    reconciliation_date DATE NOT NULL,
    expected_cash DECIMAL(15,2) NOT NULL,
    submitted_cash DECIMAL(15,2) NOT NULL,
    variance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    verified_by UUID,
    remarks TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cr_officer FOREIGN KEY (officer_id) REFERENCES users(id),
    CONSTRAINT fk_cr_branch FOREIGN KEY (branch_id) REFERENCES branch(id),
    CONSTRAINT fk_cr_verifier FOREIGN KEY (verified_by) REFERENCES users(id),
    CONSTRAINT uq_cr_officer_date UNIQUE (officer_id, reconciliation_date)
);

CREATE INDEX idx_cp_officer_date ON collection_plans(officer_id, collection_date);
CREATE INDEX idx_fv_officer_date ON field_visits(officer_id, visit_date);

-- Add FR6 fields to repayment_transactions
ALTER TABLE repayment_transactions 
    ADD COLUMN gps_lat DECIMAL(10,6),
    ADD COLUMN gps_lng DECIMAL(10,6),
    ADD COLUMN is_offline_sync BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN synced_at TIMESTAMP;
