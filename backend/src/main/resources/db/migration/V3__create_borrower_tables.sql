CREATE TABLE borrowers (
    borrower_id UUID PRIMARY KEY,
    brn VARCHAR(50) UNIQUE NOT NULL,
    aadhaar_hash VARCHAR(64) NOT NULL,
    pan_number VARCHAR(255) UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    mobile VARCHAR(20) UNIQUE NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    address_village VARCHAR(100) NOT NULL,
    address_district VARCHAR(100) NOT NULL,
    address_state VARCHAR(100) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    income_monthly DECIMAL(10,2) NOT NULL,
    occupation_type VARCHAR(100) NOT NULL,
    cibil_score INTEGER,
    credit_bureau_date DATE,
    kyc_status VARCHAR(50) NOT NULL,
    kyc_rejection_reason VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE borrower_documents (
    document_id UUID PRIMARY KEY,
    borrower_id UUID NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    reference_path VARCHAR(500) NOT NULL,
    verification_status VARCHAR(50) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (borrower_id) REFERENCES borrowers(borrower_id)
);
