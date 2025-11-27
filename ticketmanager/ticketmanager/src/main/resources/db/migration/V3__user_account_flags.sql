ALTER TABLE users
  ADD COLUMN enabled boolean NOT NULL DEFAULT true,
  ADD COLUMN locked boolean NOT NULL DEFAULT false,
  ADD COLUMN last_login_at timestamp with time zone;

-- Asigură unicitatea emailului dacă nu există
CREATE UNIQUE INDEX IF NOT EXISTS ux_users_email ON users(email);
