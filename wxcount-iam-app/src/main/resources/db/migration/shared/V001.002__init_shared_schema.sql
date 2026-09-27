SELECT pg_advisory_xact_lock(hashtext('tangka_install_extensions'));

CREATE EXTENSION IF NOT EXISTS ltree WITH SCHEMA public;

CREATE EXTENSION IF NOT EXISTS pg_trgm WITH SCHEMA public;
