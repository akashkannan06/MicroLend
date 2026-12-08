CREATE TABLE operating_expenses (
    expense_id UUID PRIMARY KEY,
    branch_id UUID NOT NULL REFERENCES branch(id),
    expense_date DATE NOT NULL,
    category VARCHAR(50) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    description TEXT,
    recorded_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE custom_reports (
    report_id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    selected_fields JSONB NOT NULL,
    filters JSONB,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
