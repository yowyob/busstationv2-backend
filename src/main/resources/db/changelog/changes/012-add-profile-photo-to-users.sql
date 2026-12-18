--liquibase formatted sql
--changeset yowyob:12

ALTER TABLE users ADD COLUMN IF NOT EXISTS profile_photo_url VARCHAR(512);
