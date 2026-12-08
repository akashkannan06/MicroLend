-- V15__fr11_branch_and_staff_management.sql
-- Migration for FR11 Branch and Staff Management

-- 1. Branch Hierarchy Modifications
ALTER TABLE branch ADD COLUMN parent_id UUID;
ALTER TABLE branch ADD COLUMN branch_type VARCHAR(50);
ALTER TABLE branch ADD CONSTRAINT fk_branch_parent FOREIGN KEY (parent_id) REFERENCES branch(id);

-- Update existing branches to be BRANCH type
UPDATE branch SET branch_type = 'BRANCH' WHERE branch_type IS NULL;

-- 2. Loan Officer Profiles
CREATE TABLE loan_officer_profiles (
    profile_id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    territory VARCHAR(255),
    performance_score DECIMAL(5,2),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_officer_profile_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 3. Loan Officer Targets
CREATE TABLE loan_officer_targets (
    target_id UUID PRIMARY KEY,
    officer_id UUID NOT NULL,
    target_month INT NOT NULL,
    target_year INT NOT NULL,
    target_disbursement_amount DECIMAL(15,2) NOT NULL,
    target_loan_count INT NOT NULL,
    target_collection_efficiency DECIMAL(5,2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_officer_target_user FOREIGN KEY (officer_id) REFERENCES users(id),
    CONSTRAINT uq_officer_target_month_year UNIQUE (officer_id, target_month, target_year)
);

-- 4. Incentive Slabs
CREATE TABLE incentive_slabs (
    slab_id UUID PRIMARY KEY,
    min_achievement_percent DECIMAL(5,2) NOT NULL,
    max_achievement_percent DECIMAL(5,2) NOT NULL,
    incentive_amount DECIMAL(15,2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

-- 5. Officer Incentives
CREATE TABLE officer_incentives (
    incentive_id UUID PRIMARY KEY,
    officer_id UUID NOT NULL,
    target_month INT NOT NULL,
    target_year INT NOT NULL,
    calculated_incentive DECIMAL(15,2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_officer_incentive_user FOREIGN KEY (officer_id) REFERENCES users(id)
);

-- 6. Training Programs
CREATE TABLE training_programs (
    program_id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    required_role VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

-- 7. Training Attendance
CREATE TABLE training_attendance (
    attendance_id UUID PRIMARY KEY,
    program_id UUID NOT NULL,
    officer_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL,
    certification_date DATE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_attendance_program FOREIGN KEY (program_id) REFERENCES training_programs(program_id),
    CONSTRAINT fk_attendance_officer FOREIGN KEY (officer_id) REFERENCES users(id),
    CONSTRAINT uq_attendance_program_officer UNIQUE (program_id, officer_id)
);

-- 8. Visit Plans
CREATE TABLE visit_plans (
    plan_id UUID PRIMARY KEY,
    officer_id UUID NOT NULL,
    borrower_id UUID,
    group_id UUID,
    planned_date DATE NOT NULL,
    purpose VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_visit_plan_officer FOREIGN KEY (officer_id) REFERENCES users(id),
    CONSTRAINT fk_visit_plan_borrower FOREIGN KEY (borrower_id) REFERENCES borrowers(borrower_id),
    CONSTRAINT fk_visit_plan_group FOREIGN KEY (group_id) REFERENCES loan_groups(group_id)
);

-- 9. Branch Audits
CREATE TABLE branch_audits (
    audit_id UUID PRIMARY KEY,
    branch_id UUID NOT NULL,
    auditor_id UUID NOT NULL,
    audit_date DATE NOT NULL,
    compliance_score DECIMAL(5,2),
    remarks TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_audit_branch FOREIGN KEY (branch_id) REFERENCES branch(id),
    CONSTRAINT fk_audit_auditor FOREIGN KEY (auditor_id) REFERENCES users(id)
);

-- 10. Audit Checklist Items
CREATE TABLE audit_checklist_items (
    item_id UUID PRIMARY KEY,
    audit_id UUID NOT NULL,
    check_name VARCHAR(255) NOT NULL,
    is_passed BOOLEAN NOT NULL,
    remarks TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_checklist_audit FOREIGN KEY (audit_id) REFERENCES branch_audits(audit_id)
);
