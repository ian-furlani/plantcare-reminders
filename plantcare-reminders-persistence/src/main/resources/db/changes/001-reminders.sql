--liquibase formatted sql

--changeset ekipa01:1
CREATE TABLE reminders (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    plant_ownership_id UUID NOT NULL,
    header VARCHAR(255) NOT NULL,
    body TEXT,
    status VARCHAR(31) NOT NULL CHECK (status in ('IN_PROGRESS', 'COMPLETED', 'DISMISSED', 'TIMED_OUT')),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    valid_until TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE
);
