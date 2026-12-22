-- WeeMeet Database Schema Migration V3 (Dynamic Statuses Table)
CREATE TABLE IF NOT EXISTS statuses (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    badge_style VARCHAR(255)
);

INSERT INTO statuses (code, name, display_order, badge_style) VALUES
('TODO', 'TODO', 1, 'bg-zinc-100 text-zinc-800'),
('IN_PROGRESS', 'IN_PROGRESS', 2, 'bg-blue-100 text-blue-800'),
('IN_REVIEW', 'IN_REVIEW', 3, 'bg-amber-100 text-amber-800'),
('DONE', 'DONE', 4, 'bg-emerald-100 text-emerald-800'),
('HOLD', 'HOLD', 5, 'bg-purple-100 text-purple-800')
ON CONFLICT (code) DO NOTHING;
