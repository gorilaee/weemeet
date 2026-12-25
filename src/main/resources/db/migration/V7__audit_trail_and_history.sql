-- V7: Add meeting audit logs table and duration column to meeting_sessions
CREATE TABLE IF NOT EXISTS meeting_audit_logs (
    id SERIAL PRIMARY KEY,
    action VARCHAR(100) NOT NULL,
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE meeting_sessions ADD COLUMN IF NOT EXISTS duration_seconds BIGINT;
