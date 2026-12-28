ALTER TABLE mail_configs ADD COLUMN IF NOT EXISTS head_dept_email VARCHAR(255) DEFAULT 'head.dept@weemeet.internal';
