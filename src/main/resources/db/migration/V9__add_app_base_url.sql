ALTER TABLE mail_configs ADD COLUMN IF NOT EXISTS app_base_url VARCHAR(255) DEFAULT 'http://localhost:8080/weemeet';
