CREATE TYPE user_status AS ENUM (
    'ACTIVE',
    'BANNED',
    'SUSPENDED'
);

ALTER TABLE users
    ADD COLUMN status user_status NOT NULL DEFAULT 'ACTIVE';






