-- Apply once to an existing H2 database before starting with DDL_AUTO=validate.
ALTER TABLE app_users ADD COLUMN IF NOT EXISTS branch_id BIGINT;
ALTER TABLE app_users ADD COLUMN IF NOT EXISTS platform_admin BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS branch_id BIGINT;
ALTER TABLE doctors ADD COLUMN IF NOT EXISTS branch_id BIGINT;
INSERT INTO clinic_branches (name, code, address, phone, active, created_at)
SELECT 'Main Clinic', 'DEFAULT', NULL, NULL, TRUE, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM clinic_branches WHERE UPPER(code) = 'DEFAULT');
UPDATE patients SET branch_id = (SELECT id FROM clinic_branches WHERE UPPER(code) = 'DEFAULT') WHERE branch_id IS NULL;
UPDATE doctors SET branch_id = (SELECT id FROM clinic_branches WHERE UPPER(code) = 'DEFAULT') WHERE branch_id IS NULL;
CREATE INDEX IF NOT EXISTS idx_patients_branch_id ON patients(branch_id);
CREATE INDEX IF NOT EXISTS idx_doctors_branch_id ON doctors(branch_id);
CREATE INDEX IF NOT EXISTS idx_app_users_branch_id ON app_users(branch_id);
ALTER TABLE patients ADD CONSTRAINT IF NOT EXISTS fk_patients_branch FOREIGN KEY (branch_id) REFERENCES clinic_branches(id);
ALTER TABLE doctors ADD CONSTRAINT IF NOT EXISTS fk_doctors_branch FOREIGN KEY (branch_id) REFERENCES clinic_branches(id);
ALTER TABLE app_users ADD CONSTRAINT IF NOT EXISTS fk_app_users_branch FOREIGN KEY (branch_id) REFERENCES clinic_branches(id);
