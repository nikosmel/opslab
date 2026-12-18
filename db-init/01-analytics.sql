-- Runs ONCE, the first time the Postgres container starts with an empty data volume.
-- Creates a separate database + user for the analytics service (database-per-service).
-- Dev-only password: real secrets never go in git (step 4 uses Kubernetes Secrets).
CREATE USER analytics WITH PASSWORD 'analytics';
CREATE DATABASE analytics OWNER analytics;
-- The shortener's user must not be able to connect to the analytics database.
REVOKE CONNECT ON DATABASE analytics FROM PUBLIC;
