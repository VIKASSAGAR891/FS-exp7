-- ============================================================
-- Seed data for RBAC demonstration
--
-- Passwords are BCrypt-encoded:
--   user1   →  user123
--   admin1  →  admin123
-- ============================================================

INSERT INTO users (username, password, role, enabled) VALUES
  ('user1',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ROLE_USER',  true),
  ('admin1', '$2a$10$GRLdNijSQMUvl/au9ofL.eDwmoohzzS7.rmNSJZ.0FxO/BTk2ZpAm', 'ROLE_ADMIN', true);
