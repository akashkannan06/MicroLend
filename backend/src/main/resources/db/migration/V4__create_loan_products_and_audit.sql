CREATE TABLE audit_log (
    log_id UUID PRIMARY KEY,
    entity_name VARCHAR(100) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    action VARCHAR(50) NOT NULL,
    performed_by UUID, -- references users(user_id) if we had a FK, but keeping it loose is sometimes better for audit. We'll add FK for data integrity.
    old_value TEXT,
    new_value TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (performed_by) REFERENCES users(id)
);

CREATE TABLE loan_products (
    product_id UUID PRIMARY KEY,
    product_code VARCHAR(50) NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    description TEXT,
    min_amount DECIMAL(12,2) NOT NULL,
    max_amount DECIMAL(12,2) NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL,
    interest_method VARCHAR(20) NOT NULL,
    tenure_months_options TEXT NOT NULL,
    repayment_frequency VARCHAR(20) NOT NULL,
    processing_fee_pct DECIMAL(5,2) NOT NULL,
    insurance_premium_pct DECIMAL(5,2) NOT NULL,
    cycle_number INTEGER,
    
    -- Eligibility criteria from FR2
    min_cibil_score INTEGER,
    min_membership_months INTEGER,
    max_dpd INTEGER,
    
    -- Versioning & Status
    version INTEGER NOT NULL DEFAULT 1,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_product_code_version UNIQUE (product_code, version)
);
