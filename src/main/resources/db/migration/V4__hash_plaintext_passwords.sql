-- Replaces the plaintext passwords with BCrypt hashes. One-way: the originals cannot be restored.
-- jOOQ codegen skips this block: it changes no table, and its H2 database has no pgcrypto.
-- [jooq ignore start]
CREATE EXTENSION IF NOT EXISTS pgcrypto;

UPDATE person SET password = crypt(password, gen_salt('bf', 10));
-- [jooq ignore stop]
