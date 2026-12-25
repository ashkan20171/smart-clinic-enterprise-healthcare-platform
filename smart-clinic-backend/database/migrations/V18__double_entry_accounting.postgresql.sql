CREATE TABLE IF NOT EXISTS ledger_accounts (
 id BIGSERIAL PRIMARY KEY,
 code VARCHAR(12) NOT NULL UNIQUE,
 name VARCHAR(120) NOT NULL,
 type VARCHAR(16) NOT NULL,
 system_account BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE IF NOT EXISTS journal_entries (
 id BIGSERIAL PRIMARY KEY,
 branch_id BIGINT,
 entry_date DATE NOT NULL,
 description VARCHAR(240) NOT NULL,
 reference VARCHAR(120),
 source_type VARCHAR(32) NOT NULL,
 source_id BIGINT,
 created_by VARCHAR(120) NOT NULL,
 posted_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_journal_branch_date ON journal_entries(branch_id,entry_date);
CREATE INDEX IF NOT EXISTS idx_journal_source ON journal_entries(source_type,source_id);
CREATE TABLE IF NOT EXISTS journal_lines (
 id BIGSERIAL PRIMARY KEY,
 entry_id BIGINT NOT NULL REFERENCES journal_entries(id),
 account_code VARCHAR(12) NOT NULL,
 account_name VARCHAR(120) NOT NULL,
 debit NUMERIC(19,2) NOT NULL,
 credit NUMERIC(19,2) NOT NULL,
 memo VARCHAR(180)
);
CREATE INDEX IF NOT EXISTS idx_journal_line_account ON journal_lines(account_code);
CREATE INDEX IF NOT EXISTS idx_journal_line_entry ON journal_lines(entry_id);
INSERT INTO ledger_accounts(code,name,type,system_account) VALUES
('1000','صندوق نقدی','ASSET',TRUE),('1010','حساب بانکی','ASSET',TRUE),('1020','وجوه در راه کارت و آنلاین','ASSET',TRUE),
('1100','حساب‌های دریافتنی','ASSET',TRUE),('1500','دارایی ثابت','ASSET',TRUE),('1590','استهلاک انباشته','CONTRA_ASSET',TRUE),
('2000','حساب‌های پرداختنی','LIABILITY',TRUE),('2100','مالیات و عوارض پرداختنی','LIABILITY',TRUE),
('3000','سرمایه و حقوق مالکانه','EQUITY',TRUE),('3100','سود انباشته','EQUITY',TRUE),
('4000','درآمد خدمات درمانی','REVENUE',TRUE),('4010','سایر درآمدها','REVENUE',TRUE),
('5000','هزینه حقوق و دستمزد','EXPENSE',TRUE),('5010','هزینه اجاره','EXPENSE',TRUE),('5020','هزینه آب و برق و گاز','EXPENSE',TRUE),
('5030','هزینه ملزومات پزشکی','EXPENSE',TRUE),('5040','هزینه دارو','EXPENSE',TRUE),('5050','هزینه تجهیزات','EXPENSE',TRUE),
('5060','هزینه نگهداری و تعمیرات','EXPENSE',TRUE),('5070','هزینه بازاریابی','EXPENSE',TRUE),('5080','هزینه بیمه','EXPENSE',TRUE),
('5090','هزینه اداری','EXPENSE',TRUE),('5099','سایر هزینه‌ها','EXPENSE',TRUE),('5100','هزینه استهلاک','EXPENSE',TRUE)
ON CONFLICT(code) DO NOTHING;
