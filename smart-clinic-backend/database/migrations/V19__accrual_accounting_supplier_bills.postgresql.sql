ALTER TABLE ledger_accounts ADD COLUMN IF NOT EXISTS system_account BOOLEAN NOT NULL DEFAULT TRUE;
UPDATE ledger_accounts SET name='مطالبات از بیماران' WHERE code='1100';
UPDATE ledger_accounts SET name='حساب‌های پرداختنی تأمین‌کنندگان' WHERE code='2000';
INSERT INTO ledger_accounts (code,name,type,system_account) VALUES ('1110','مطالبات از شرکت‌های بیمه','ASSET',TRUE) ON CONFLICT (code) DO NOTHING;
INSERT INTO ledger_accounts (code,name,type,system_account) VALUES ('2010','بدهی‌های تجاری متفرقه','LIABILITY',TRUE) ON CONFLICT (code) DO NOTHING;
CREATE TABLE IF NOT EXISTS supplier_bills (id BIGSERIAL PRIMARY KEY, version BIGINT NOT NULL DEFAULT 0, branch_id BIGINT, supplier_name VARCHAR(160) NOT NULL, invoice_number VARCHAR(80) NOT NULL, expense_account_code VARCHAR(12) NOT NULL, amount NUMERIC(19,2) NOT NULL, paid_amount NUMERIC(19,2) NOT NULL DEFAULT 0, issue_date DATE NOT NULL, due_date DATE NOT NULL, status VARCHAR(20) NOT NULL, created_by VARCHAR(120) NOT NULL, created_at TIMESTAMPTZ NOT NULL, CONSTRAINT uk_supplier_bill_ref UNIQUE(branch_id,invoice_number));
CREATE INDEX IF NOT EXISTS idx_supplier_bill_branch_due ON supplier_bills(branch_id,due_date);
