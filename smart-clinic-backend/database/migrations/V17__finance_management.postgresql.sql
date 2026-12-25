CREATE TABLE IF NOT EXISTS finance_expenses (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT,
    category VARCHAR(32) NOT NULL,
    description VARCHAR(240) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    expense_date DATE NOT NULL,
    payment_method VARCHAR(24),
    reference VARCHAR(120),
    created_by VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_finance_expense_branch_date ON finance_expenses(branch_id, expense_date);
CREATE INDEX IF NOT EXISTS idx_finance_expense_date ON finance_expenses(expense_date);

CREATE TABLE IF NOT EXISTS finance_budgets (
    id BIGSERIAL PRIMARY KEY,
    branch_id BIGINT,
    category VARCHAR(32) NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    note VARCHAR(240),
    created_by VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_finance_budget_branch_period ON finance_budgets(branch_id, period_start, period_end);
