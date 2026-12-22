-- WeeMeet Database Schema Migration V4 (Fix Badge Styles for Bootstrap 5)
UPDATE statuses SET badge_style = 'bg-secondary text-white' WHERE code = 'TODO';
UPDATE statuses SET badge_style = 'bg-primary text-white' WHERE code = 'IN_PROGRESS';
UPDATE statuses SET badge_style = 'bg-warning text-dark' WHERE code = 'IN_REVIEW';
UPDATE statuses SET badge_style = 'bg-success text-white' WHERE code = 'DONE';
UPDATE statuses SET badge_style = 'bg-dark text-white' WHERE code = 'HOLD';
