CREATE TABLE verification_tokens (
  id bigserial PRIMARY KEY,
  user_id bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token varchar(100) NOT NULL,
  expires_at timestamp with time zone NOT NULL,
  used boolean NOT NULL DEFAULT false
);

CREATE UNIQUE INDEX ux_verification_token ON verification_tokens(token);

CREATE TABLE password_reset_tokens (
  id bigserial PRIMARY KEY,
  user_id bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token varchar(100) NOT NULL,
  expires_at timestamp with time zone NOT NULL,
  used boolean NOT NULL DEFAULT false
);

CREATE UNIQUE INDEX ux_password_token ON password_reset_tokens(token);
