--liquibase formatted sql
--changeset yowyob:14

ALTER TABLE reservations ADD COLUMN IF NOT EXISTS qr_token VARCHAR(255) UNIQUE;
