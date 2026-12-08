CREATE TABLE loan_groups (
    group_id UUID PRIMARY KEY,
    group_type VARCHAR(20) NOT NULL,
    group_name VARCHAR(100) NOT NULL,
    group_leader_id UUID,
    branch_id UUID NOT NULL,
    loan_officer_id UUID NOT NULL,
    formation_date DATE NOT NULL,
    grt_date DATE,
    grt_status VARCHAR(20),
    cohesion_score DECIMAL(4,2),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    meeting_day VARCHAR(15),
    meeting_frequency VARCHAR(20),
    graduation_status VARCHAR(20),
    graduation_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_group_leader FOREIGN KEY (group_leader_id) REFERENCES borrowers(borrower_id),
    CONSTRAINT fk_group_branch FOREIGN KEY (branch_id) REFERENCES branch(id),
    CONSTRAINT fk_group_officer FOREIGN KEY (loan_officer_id) REFERENCES users(id)
);

CREATE TABLE group_members (
    membership_id UUID PRIMARY KEY,
    group_id UUID NOT NULL,
    borrower_id UUID NOT NULL,
    joined_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    left_date DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_member_group FOREIGN KEY (group_id) REFERENCES loan_groups(group_id),
    CONSTRAINT fk_member_borrower FOREIGN KEY (borrower_id) REFERENCES borrowers(borrower_id),
    CONSTRAINT uq_group_member UNIQUE (group_id, borrower_id)
);

CREATE TABLE group_meetings (
    meeting_id UUID PRIMARY KEY,
    group_id UUID NOT NULL,
    meeting_date DATE NOT NULL,
    meeting_type VARCHAR(20) NOT NULL,
    location VARCHAR(255),
    facilitator_id UUID,
    minutes TEXT,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_meeting_group FOREIGN KEY (group_id) REFERENCES loan_groups(group_id),
    CONSTRAINT fk_meeting_facilitator FOREIGN KEY (facilitator_id) REFERENCES users(id)
);

CREATE TABLE group_attendance (
    attendance_id UUID PRIMARY KEY,
    meeting_id UUID NOT NULL,
    member_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attendance_meeting FOREIGN KEY (meeting_id) REFERENCES group_meetings(meeting_id),
    CONSTRAINT fk_attendance_member FOREIGN KEY (member_id) REFERENCES borrowers(borrower_id),
    CONSTRAINT uq_meeting_member UNIQUE (meeting_id, member_id)
);

CREATE TABLE group_consensus (
    consensus_id UUID PRIMARY KEY,
    group_id UUID NOT NULL,
    decision VARCHAR(255) NOT NULL,
    decision_date DATE NOT NULL,
    participating_members TEXT,
    result VARCHAR(20) NOT NULL,
    remarks TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_consensus_group FOREIGN KEY (group_id) REFERENCES loan_groups(group_id)
);

CREATE TABLE group_guarantees (
    guarantee_id UUID PRIMARY KEY,
    group_id UUID NOT NULL,
    guarantor_id UUID NOT NULL,
    guaranteed_borrower_id UUID NOT NULL,
    guarantee_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    consent_metadata TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_guarantee_group FOREIGN KEY (group_id) REFERENCES loan_groups(group_id),
    CONSTRAINT fk_guarantee_guarantor FOREIGN KEY (guarantor_id) REFERENCES borrowers(borrower_id),
    CONSTRAINT fk_guarantee_borrower FOREIGN KEY (guaranteed_borrower_id) REFERENCES borrowers(borrower_id)
);
