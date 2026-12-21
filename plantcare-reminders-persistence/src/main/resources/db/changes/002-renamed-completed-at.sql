--liquibase formatted sql

--changeset ekipa01:2
ALTER TABLE reminders RENAME COLUMN completed_at TO resolved_at;
