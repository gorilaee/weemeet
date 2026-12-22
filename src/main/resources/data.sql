-- Seed Users (PICs)
INSERT INTO users (id, name, email, role) VALUES (1, 'Mas Joko', 'joko@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (2, 'Mas Panji', 'panji@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (3, 'Mas Ilham', 'ilham@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (4, 'Mas Ikbal', 'ikbal@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (5, 'Mas Hadyan', 'hadyan@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (6, 'Mas Endang', 'endang@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (7, 'Mba Siska', 'siska@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (8, 'Mas Anam', 'anam@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (9, 'Mas Hadi', 'hadi@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (10, 'Mas Thole', 'thole@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (11, 'Mas Natan', 'natan@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (12, 'Mas Rachmad', 'rachmad@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (13, 'Mas Bima', 'bima@weemeet.internal', 'MEMBER') ON CONFLICT (name) DO NOTHING;
INSERT INTO users (id, name, email, role) VALUES (14, 'Head Dept', 'headdept@weemeet.internal', 'HEAD_DEPT') ON CONFLICT (name) DO NOTHING;

-- Seed Sample Tasks based on notes.txt
INSERT INTO tasks (id, user_id, task_number, title, status, notes) VALUES (1, 1, 1, 'Pefindo baru (prioritas 1 dan 4) (bareng mas endang)', 'DONE', 'Sudah naik ke production.') ON CONFLICT DO NOTHING;
INSERT INTO tasks (id, user_id, task_number, title, status, notes) VALUES (2, 1, 2, 'MPF', 'IN_PROGRESS', 'Transaksi adjustment sudah ditest, charging masih nunggu spek dari Yoan.') ON CONFLICT DO NOTHING;
INSERT INTO tasks (id, user_id, task_number, title, status, notes) VALUES (3, 2, 1, 'Idle timeout', 'DONE', 'Sudah up ke production.') ON CONFLICT DO NOTHING;
INSERT INTO tasks (id, user_id, task_number, title, status, notes) VALUES (4, 2, 2, 'Field settlement status. Perlu dikembangin di pelunasan di host', 'IN_PROGRESS', 'Belum ditesting ulang.') ON CONFLICT DO NOTHING;
INSERT INTO tasks (id, user_id, task_number, title, status, notes) VALUES (5, 3, 1, 'BDS-loan (collateral, history, activity today, loan assignment, loan charge)', 'IN_PROGRESS', 'Activity today sudah naik.') ON CONFLICT DO NOTHING;
INSERT INTO tasks (id, user_id, task_number, title, status, notes) VALUES (6, 4, 1, 'Join financing core system (COBS, ITEC, MACF)', 'IN_PROGRESS', 'Sudah integrasi ke FE.') ON CONFLICT DO NOTHING;
