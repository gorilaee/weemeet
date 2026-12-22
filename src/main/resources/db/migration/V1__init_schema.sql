-- WeeMeet Database Schema Migration V1 (BigSerial for Long IDs)
-- Compatible with PostgreSQL (offline deployment)

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255),
    role VARCHAR(50) NOT NULL DEFAULT 'MEMBER'
);

CREATE TABLE IF NOT EXISTS tasks (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    task_number INTEGER NOT NULL,
    title TEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'TODO',
    notes TEXT,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS meeting_sessions (
    id BIGSERIAL PRIMARY KEY,
    moderator_id BIGINT REFERENCES users(id),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    summary_notes TEXT
);

CREATE TABLE IF NOT EXISTS task_histories (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES tasks(id),
    changed_by_id BIGINT REFERENCES users(id),
    diff_summary TEXT,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS moderator_requests (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    token VARCHAR(255) NOT NULL UNIQUE,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP
);
