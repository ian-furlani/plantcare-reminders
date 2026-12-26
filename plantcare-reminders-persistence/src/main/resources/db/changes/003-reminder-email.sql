--liquibase formatted sql

--changeset ekipa01:3
ALTER TABLE reminders 
    ADD COLUMN user_email VARCHAR(255), 
    ADD COLUMN emailed_at TIMESTAMP WITH TIME ZONE;
