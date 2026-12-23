-- WeeMeet Mock Data Seeding V2
-- Seeds mock team members and mock sample tasks (100% mocked data, no confidential notes)

INSERT INTO users (id, name, email, role) VALUES
(1, 'Alice Johnson', 'alice@weemeet.internal', 'TEAM_LEAD'),
(2, 'Bob Smith', 'bob@weemeet.internal', 'DEVELOPER'),
(3, 'Charlie Davis', 'charlie@weemeet.internal', 'DEVELOPER'),
(4, 'Diana Prince', 'diana@weemeet.internal', 'QA_ENGINEER'),
(5, 'Evan Wright', 'evan@weemeet.internal', 'DEVOPS')
ON CONFLICT (name) DO NOTHING;

-- Reset sequence for users
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));

INSERT INTO tasks (id, user_id, task_number, title, status, notes) VALUES
(1, 1, 1, 'Design system architecture and component guidelines', 'DONE', 'Approved by architecture board.'),
(2, 1, 2, 'Setup core database schema and migrations', 'DONE', 'Flyway migrations validated successfully.'),
(3, 2, 1, 'Implement authentication and authorization module', 'IN_PROGRESS', 'JWT token generation in progress.'),
(4, 2, 2, 'Build real-time Kanban board interface', 'IN_PROGRESS', 'UI styling aligned with theme guidelines.'),
(5, 3, 1, 'Develop REST APIs for team task management', 'TODO', 'Pending API spec review.'),
(6, 4, 1, 'Write end-to-end integration test suite', 'TODO', 'Scheduled for next sprint.'),
(7, 5, 1, 'Configure automated CI/CD pipeline and WAR packaging', 'DONE', 'Successfully deployed to Apache Tomcat.')
ON CONFLICT (id) DO NOTHING;

-- Reset sequence for tasks
SELECT setval('tasks_id_seq', (SELECT MAX(id) FROM tasks));
