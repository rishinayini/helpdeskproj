-- Sample users for the role selector (spec §1: no real login).
-- Run after the backend has started once (Hibernate creates the tables):
--   psql -U helpdesk -d helpdesk -f database/seed-data.sql
-- TODO (Day 3): fill in once the users table exists, e.g.
-- INSERT INTO users (name, email, role, created_at) VALUES
--   ('Alice Employee', 'alice@example.com', 'EMPLOYEE', now()),
--   ('Sam Agent',      'sam@example.com',   'SUPPORT_AGENT', now()),
--   ('Ada Admin',      'ada@example.com',   'ADMIN', now())
-- ON CONFLICT (email) DO NOTHING;
INSERT INTO users (name, email, role, created_at) VALUES
  ('Alice Employee', 'alice@example.com', 'EMPLOYEE',      now()),
  ('Bob Employee',   'bob@example.com',   'EMPLOYEE',      now()),
  ('Sam Agent',      'sam@example.com',   'SUPPORT_AGENT', now()),
  ('Ada Admin',      'ada@example.com',   'ADMIN',         now())
ON CONFLICT (email) DO NOTHING;

INSERT INTO tickets (title, description, priority, status, created_by, assigned_to, created_at, updated_at)
SELECT v.title, v.description, v.priority, v.status, creator.id, agent.id,
       now() - v.days_ago * interval '1 day', now()
FROM (VALUES
  ('Unable to access email',  'Email login is failing',     'HIGH',     'IN_PROGRESS', 'alice@example.com', 'sam@example.com', 1),
  ('Laptop will not turn on', 'Black screen since Monday',  'CRITICAL', 'OPEN',        'bob@example.com',   NULL,              2),
  ('Printer is jammed',       'Second floor printer',       'LOW',      'OPEN',        'alice@example.com', NULL,              3),
  ('VPN keeps disconnecting', 'Drops every ten minutes',    'HIGH',     'OPEN',        'bob@example.com',   'sam@example.com', 4),
  ('Need a second monitor',   'For the new desk',           'LOW',      'RESOLVED',    'alice@example.com', 'sam@example.com', 5),
  ('Password reset',          'Locked out of my account',   'MEDIUM',   'CLOSED',      'bob@example.com',   'sam@example.com', 6)
) AS v(title, description, priority, status, creator_email, agent_email, days_ago)
JOIN users creator ON creator.email = v.creator_email
LEFT JOIN users agent ON agent.email = v.agent_email
WHERE NOT EXISTS (SELECT 1 FROM tickets t WHERE t.title = v.title);

INSERT INTO ticket_comments (ticket_id, user_id, comment, created_at)
SELECT t.id, u.id, 'I am looking into this now.', now()
FROM tickets t, users u
WHERE t.title = 'Unable to access email' AND u.email = 'sam@example.com'
  AND NOT EXISTS (SELECT 1 FROM ticket_comments c WHERE c.ticket_id = t.id);