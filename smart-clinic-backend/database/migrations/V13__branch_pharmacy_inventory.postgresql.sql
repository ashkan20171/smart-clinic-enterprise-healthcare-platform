-- Apply after V12 and before starting Stage 14 with DDL_AUTO=validate.
-- Legacy single-clinic medicine records are assigned to DEFAULT, preserving stock history.
ALTER TABLE medicines ADD COLUMN IF NOT EXISTS branch_id BIGINT;
UPDATE medicines
SET branch_id = (SELECT id FROM clinic_branches WHERE UPPER(code) = 'DEFAULT')
WHERE branch_id IS NULL;

DO $$ BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_medicines_branch') THEN
    ALTER TABLE medicines ADD CONSTRAINT fk_medicines_branch
      FOREIGN KEY (branch_id) REFERENCES clinic_branches(id);
  END IF;
END $$;

ALTER TABLE medicines ALTER COLUMN branch_id SET NOT NULL;
CREATE INDEX IF NOT EXISTS idx_medicines_branch_name ON medicines(branch_id, name);
CREATE INDEX IF NOT EXISTS idx_stock_movements_medicine ON stock_movements(medicine_id);
