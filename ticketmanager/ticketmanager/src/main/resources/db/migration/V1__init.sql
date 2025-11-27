create table if not exists users (
  id bigserial primary key,
  name varchar(100) not null,
  email varchar(150) not null unique,
  password_hash varchar(100) not null,
  role varchar(20) not null,
  created_at timestamp not null default now()
);
