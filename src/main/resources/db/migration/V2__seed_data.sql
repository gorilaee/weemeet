-- WeeMeet Data Seeding V2
-- Seeds PICs and initial tasks from notes.txt

INSERT INTO users (id, name, email, role) VALUES
(1, 'Mas Joko', 'joko@weemeet.internal', 'MEMBER'),
(2, 'Mas Panji', 'panji@weemeet.internal', 'MEMBER'),
(3, 'Mas Ilham', 'ilham@weemeet.internal', 'MEMBER'),
(4, 'Mas Ikbal', 'ikbal@weemeet.internal', 'MEMBER'),
(5, 'Mas Hadyan', 'hadyan@weemeet.internal', 'MEMBER'),
(6, 'Mas Endang', 'endang@weemeet.internal', 'MEMBER'),
(7, 'Mba Siska', 'siska@weemeet.internal', 'MEMBER'),
(8, 'Mas Anam', 'anam@weemeet.internal', 'MEMBER'),
(9, 'Mas Hadi', 'hadi@weemeet.internal', 'MEMBER'),
(10, 'Mas Thole', 'thole@weemeet.internal', 'MEMBER'),
(11, 'Mas Natan', 'natan@weemeet.internal', 'MEMBER'),
(12, 'Mas Rachmad', 'rachmad@weemeet.internal', 'MEMBER'),
(13, 'Mas Bima', 'bima@weemeet.internal', 'MEMBER'),
(14, 'Head Dept', 'headdept@weemeet.internal', 'HEAD_DEPT')
ON CONFLICT (name) DO NOTHING;

-- Reset sequence for users
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));

INSERT INTO tasks (id, user_id, task_number, title, status, notes) VALUES
(1, 1, 1, 'Pefindo baru (prioritas 1 dan 4) (bareng mas endang)', 'DONE', 'Sudah naik ke production.'),
(2, 1, 2, 'MPF', 'IN_PROGRESS', 'Transaksi adjustment sudah ditest, charging masih nunggu spek dari Yoan.'),
(3, 2, 1, 'Idle timeout', 'DONE', 'Sudah up ke production.'),
(4, 2, 2, 'Field settlement status. Perlu dikembangin di pelunasan di host', 'IN_PROGRESS', 'Belum ditesting ulang.'),
(5, 3, 1, 'BDS-loan (collateral, history, activity today, loan assignment, loan charge)', 'IN_PROGRESS', 'Activity today sudah naik.'),
(6, 4, 1, 'Join financing core system (COBS, ITEC, MACF)', 'IN_PROGRESS', 'Sudah integrasi ke FE.')
ON CONFLICT DO NOTHING;

-- Reset sequence for tasks
SELECT setval('tasks_id_seq', (SELECT MAX(id) FROM tasks));
