--liquibase formatted sql
--changeset yowyob:15

ALTER TABLE agences_voyage ADD COLUMN IF NOT EXISTS code_secret VARCHAR(255);
