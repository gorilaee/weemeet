CREATE TABLE IF NOT EXISTS mail_configs (
    id BIGSERIAL PRIMARY KEY,
    host VARCHAR(255) NOT NULL DEFAULT 'smtp.gmail.com',
    port INTEGER NOT NULL DEFAULT 587,
    username VARCHAR(255),
    password VARCHAR(255),
    from_email VARCHAR(255) DEFAULT 'noreply@weemeet.internal',
    enabled BOOLEAN NOT NULL DEFAULT FALSE
);

INSERT INTO mail_configs (id, host, port, username, password, from_email, enabled)
VALUES (1, 'smtp.gmail.com', 587, 'your-email@gmail.com', '', 'noreply@weemeet.internal', false)
ON CONFLICT (id) DO NOTHING;
