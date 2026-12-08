CREATE TABLE nominees (
    nominee_id UUID PRIMARY KEY,
    borrower_id UUID NOT NULL REFERENCES borrowers(borrower_id),
    name VARCHAR(100) NOT NULL,
    relationship VARCHAR(50) NOT NULL,
    date_of_birth DATE NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE loan_insurance_policies (
    policy_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL UNIQUE REFERENCES loans(loan_id),
    certificate_number VARCHAR(50) UNIQUE NOT NULL,
    coverage_amount DECIMAL(12,2) NOT NULL,
    premium_amount DECIMAL(10,2) NOT NULL,
    gst_amount DECIMAL(10,2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE insurance_claims (
    claim_id UUID PRIMARY KEY,
    loan_id UUID NOT NULL REFERENCES loans(loan_id),
    borrower_id UUID NOT NULL REFERENCES borrowers(borrower_id),
    death_date DATE NOT NULL,
    claim_amount DECIMAL(12,2) NOT NULL,
    insurer_reference VARCHAR(50),
    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    settlement_amount DECIMAL(12,2),
    settled_at TIMESTAMP,
    documents JSON,
    recorded_by UUID REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE insurance_settlement_transactions (
    settlement_txn_id UUID PRIMARY KEY,
    claim_id UUID NOT NULL REFERENCES insurance_claims(claim_id),
    loan_id UUID NOT NULL REFERENCES loans(loan_id),
    settlement_amount DECIMAL(12,2) NOT NULL,
    settlement_date DATE NOT NULL,
    insurer_reference VARCHAR(50),
    recorded_by UUID REFERENCES users(id),
    status VARCHAR(30) NOT NULL DEFAULT 'COMPLETED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shg_group_insurance (
    policy_id UUID PRIMARY KEY,
    group_id UUID NOT NULL REFERENCES loan_groups(group_id),
    master_policy_number VARCHAR(50) UNIQUE NOT NULL,
    provider_name VARCHAR(100) NOT NULL,
    coverage_per_member DECIMAL(12,2) NOT NULL,
    total_premium DECIMAL(12,2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
