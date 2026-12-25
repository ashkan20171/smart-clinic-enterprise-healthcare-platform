-- Apply after V12 to an existing H2 database before DDL_AUTO=validate.
ALTER TABLE medicines ADD COLUMN IF NOT EXISTS branch_id BIGINT;
UPDATE medicines SET branch_id = (SELECT id FROM clinic_branches WHERE UPPER(code) = 'DEFAULT') WHERE branch_id IS NULL;
ALTER TABLE medicines ADD CONSTRAINT IF NOT EXISTS fk_medicines_branch FOREIGN KEY (branch_id) REFERENCES clinic_branches(id);
ALTER TABLE medicines ALTER COLUMN branch_id SET NOT NULL;
CREATE INDEX IF NOT EXISTS idx_medicines_branch_name ON medicines(branch_id, name);
CREATE INDEX IF NOT EXISTS idx_stock_movements_medicine ON stock_movements(medicine_id);
