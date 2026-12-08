-- FR5: Loan, EMI Schedule and Repayment Management

CREATE TABLE loans (
    loan_id UUID PRIMARY KEY,
    loan_number VARCHAR(50) UNIQUE NOT NULL,
    application_id UUID NOT NULL,
    borrower_id UUID NOT NULL,
    product_id UUID NOT NULL,
    group_id UUID,
    branch_id UUID NOT NULL,
    principal_amount DECIMAL(15,2) NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL,
    interest_method VARCHAR(50) NOT NULL,
    repayment_frequency VARCHAR(50) NOT NULL,
    tenure_months INTEGER NOT NULL,
    disbursement_date DATE,
    maturity_date DATE,
    outstanding_principal DECIMAL(15,2) NOT NULL,
    accrued_interest DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    processing_fee DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    insurance_premium DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    loan_status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_loan_application FOREIGN KEY (application_id) REFERENCES loan_applications(application_id),
    CONSTRAINT fk_loan_borrower FOREIGN KEY (borrower_id) REFERENCES borrowers(borrower_id),
    CONSTRAINT fk_loan_product FOREIGN KEY (product_id) REFERENCES loan_products(product_id),
    CONSTRAINT fk_loan_group FOREIGN KEY (group_id) REFERENCES loan_groups(group_id),
    CONSTRAINT fk_loan_branch FOREIGN KEY (branch_id) REFERENCES branch(id)
);

CREATE TABLE emi_schedule (
    emi_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL,
    installment_number INTEGER NOT NULL,
    due_date DATE NOT NULL,
    principal_due DECIMAL(15,2) NOT NULL,
    interest_due DECIMAL(15,2) NOT NULL,
    total_due DECIMAL(15,2) NOT NULL,
    principal_paid DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    interest_paid DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    total_paid DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    outstanding_after DECIMAL(15,2) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_emi_loan FOREIGN KEY (loan_id) REFERENCES loans(loan_id),
    CONSTRAINT uq_loan_installment UNIQUE (loan_id, installment_number)
);

CREATE TABLE repayment_transactions (
    transaction_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL,
    emi_id UUID,
    transaction_ref VARCHAR(100) UNIQUE NOT NULL,
    payment_amount DECIMAL(15,2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_mode VARCHAR(50) NOT NULL DEFAULT 'CASH',
    principal_component DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    interest_component DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_txn_loan FOREIGN KEY (loan_id) REFERENCES loans(loan_id),
    CONSTRAINT fk_txn_emi FOREIGN KEY (emi_id) REFERENCES emi_schedule(emi_id)
);

CREATE INDEX idx_loans_borrower ON loans(borrower_id);
CREATE INDEX idx_loans_branch ON loans(branch_id);
CREATE INDEX idx_loans_status ON loans(loan_status);
CREATE INDEX idx_emi_loan ON emi_schedule(loan_id);
CREATE INDEX idx_emi_due_date ON emi_schedule(due_date);
CREATE INDEX idx_txn_loan ON repayment_transactions(loan_id);
