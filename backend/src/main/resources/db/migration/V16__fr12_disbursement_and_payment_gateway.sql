-- V16__fr12_disbursement_and_payment_gateway.sql

-- Bank Accounts for penny drop and disbursement destination
CREATE TABLE bank_accounts (
    bank_account_id UUID PRIMARY KEY,
    borrower_id UUID NOT NULL,
    account_number VARCHAR(100) NOT NULL,
    ifsc_code VARCHAR(20) NOT NULL,
    bank_name VARCHAR(100) NOT NULL,
    account_holder_name VARCHAR(100),
    verification_status VARCHAR(20) NOT NULL, -- PENDING, VERIFIED, FAILED
    penny_drop_ref VARCHAR(100),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_bank_acc_borrower FOREIGN KEY (borrower_id) REFERENCES borrowers(borrower_id)
);

-- Disbursement Batches for bulk NEFT uploads
CREATE TABLE disbursement_batches (
    batch_id UUID PRIMARY KEY,
    branch_id UUID NOT NULL,
    generated_by UUID NOT NULL,
    generated_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL, -- GENERATED, PROCESSED
    file_reference VARCHAR(200),
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_disb_batch_branch FOREIGN KEY (branch_id) REFERENCES branch(id),
    CONSTRAINT fk_disb_batch_user FOREIGN KEY (generated_by) REFERENCES users(id)
);

-- Disbursement Transactions
CREATE TABLE disbursement_transactions (
    disbursement_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    mode VARCHAR(20) NOT NULL, -- NEFT, RTGS, UPI, CASH
    status VARCHAR(50) NOT NULL, -- INITIATED, PENDING_VERIFICATION, PENDING_APPROVAL, PROCESSING, SUCCESS, FAILED, REVERSED, REINITIATED
    reference_number VARCHAR(100) UNIQUE,
    bank_response TEXT,
    initiated_by UUID NOT NULL,
    approved_by UUID,
    batch_id UUID,
    disbursed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_disb_txn_loan FOREIGN KEY (loan_id) REFERENCES loans(loan_id),
    CONSTRAINT fk_disb_txn_initiator FOREIGN KEY (initiated_by) REFERENCES users(id),
    CONSTRAINT fk_disb_txn_approver FOREIGN KEY (approved_by) REFERENCES users(id),
    CONSTRAINT fk_disb_txn_batch FOREIGN KEY (batch_id) REFERENCES disbursement_batches(batch_id)
);

-- UPI Payment Links for digital EMI collection
CREATE TABLE upi_payment_links (
    link_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    status VARCHAR(20) NOT NULL, -- ACTIVE, PAID, EXPIRED
    link_url VARCHAR(255) NOT NULL,
    transaction_reference VARCHAR(100),
    expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_upi_link_loan FOREIGN KEY (loan_id) REFERENCES loans(loan_id)
);

-- NACH Mandates for automatic EMI debit
CREATE TABLE nach_mandates (
    mandate_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL,
    bank_account_id UUID NOT NULL,
    mandate_reference VARCHAR(100) UNIQUE,
    status VARCHAR(20) NOT NULL, -- INITIATED, REGISTERED, FAILED, CANCELLED
    max_amount NUMERIC(15, 2) NOT NULL,
    frequency VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_nach_loan FOREIGN KEY (loan_id) REFERENCES loans(loan_id),
    CONSTRAINT fk_nach_bank_acc FOREIGN KEY (bank_account_id) REFERENCES bank_accounts(bank_account_id)
);

-- Indexes for performance
CREATE INDEX idx_disbursement_txn_loan ON disbursement_transactions(loan_id);
CREATE INDEX idx_disbursement_txn_status ON disbursement_transactions(status);
CREATE INDEX idx_bank_acc_borrower ON bank_accounts(borrower_id);
