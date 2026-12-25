-- Apply once to an existing PostgreSQL Stage 11 database BEFORE starting Stage 12 with SPRING_PROFILES_ACTIVE=prod.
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

DO $$ BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_patients_branch') THEN
    ALTER TABLE patients ADD CONSTRAINT fk_patients_branch FOREIGN KEY (branch_id) REFERENCES clinic_branches(id);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_doctors_branch') THEN
    ALTER TABLE doctors ADD CONSTRAINT fk_doctors_branch FOREIGN KEY (branch_id) REFERENCES clinic_branches(id);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_app_users_branch') THEN
    ALTER TABLE app_users ADD CONSTRAINT fk_app_users_branch FOREIGN KEY (branch_id) REFERENCES clinic_branches(id);
  END IF;
END $$;
