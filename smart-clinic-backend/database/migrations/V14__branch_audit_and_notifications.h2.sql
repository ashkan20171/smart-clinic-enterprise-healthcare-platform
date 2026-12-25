-- Stage 15: persist tenant scope for audit and notification records.
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS branch_id BIGINT;
ALTER TABLE notification_messages ADD COLUMN IF NOT EXISTS branch_id BIGINT;
CREATE INDEX IF NOT EXISTS idx_audit_branch_occurred ON audit_logs(branch_id, occurred_at);
CREATE INDEX IF NOT EXISTS idx_notification_branch_created ON notification_messages(branch_id, created_at);
-- Existing rows are intentionally left NULL: their original branch cannot be inferred safely.
