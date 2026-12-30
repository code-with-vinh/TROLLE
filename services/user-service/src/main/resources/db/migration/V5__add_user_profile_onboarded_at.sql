-- Backfills the Flyway migration for user_profiles.onboarded_at introduced with
-- onboarding state persistence (#14), which shipped without one. Required
-- because the shared config sets spring.jpa.hibernate.ddl-auto=validate.
ALTER TABLE user_profiles ADD COLUMN onboarded_at TIMESTAMP WITH TIME ZONE;
