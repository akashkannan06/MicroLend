CREATE TABLE village_organisations (
    vo_id UUID PRIMARY KEY,
    vo_name VARCHAR(100) NOT NULL,
    branch_id UUID NOT NULL REFERENCES branch(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE loan_groups
    ADD COLUMN vo_id UUID REFERENCES village_organisations(vo_id),
    ADD COLUMN shg_grade VARCHAR(20),
    ADD COLUMN bank_account_number VARCHAR(50),
    ADD COLUMN ifsc_code VARCHAR(20);

CREATE TABLE shg_savings (
    savings_id UUID PRIMARY KEY,
    group_id UUID NOT NULL REFERENCES loan_groups(group_id),
    borrower_id UUID NOT NULL REFERENCES borrowers(borrower_id),
    amount DECIMAL(10,2) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    transaction_date DATE NOT NULL,
    running_balance DECIMAL(12,2) NOT NULL,
    recorded_by_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shg_internal_loans (
    internal_loan_id UUID PRIMARY KEY,
    group_id UUID NOT NULL REFERENCES loan_groups(group_id),
    borrower_id UUID NOT NULL REFERENCES borrowers(borrower_id),
    principal DECIMAL(12,2) NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL,
    tenure_months INT NOT NULL,
    outstanding_balance DECIMAL(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    issued_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shg_meetings (
    meeting_id UUID PRIMARY KEY,
    group_id UUID NOT NULL REFERENCES loan_groups(group_id),
    meeting_date DATE NOT NULL,
    attendance_count INT NOT NULL,
    agenda TEXT,
    discussion_minutes TEXT,
    savings_collected DECIMAL(12,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shg_profit_distributions (
    distribution_id UUID PRIMARY KEY,
    group_id UUID NOT NULL REFERENCES loan_groups(group_id),
    distribution_year INT NOT NULL,
    total_profit DECIMAL(12,2) NOT NULL,
    distributed_amount DECIMAL(12,2) NOT NULL,
    distributed_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shg_capacity_building (
    training_id UUID PRIMARY KEY,
    group_id UUID NOT NULL REFERENCES loan_groups(group_id),
    training_topic VARCHAR(200) NOT NULL,
    training_date DATE NOT NULL,
    attendees_count INT NOT NULL,
    is_skill_development BOOLEAN NOT NULL DEFAULT FALSE,
    is_livelihood_activity BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
