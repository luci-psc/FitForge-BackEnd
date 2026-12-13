-- V1 is already applied in Neon, so the age rule is changed here rather than by editing V1.
ALTER TABLE individual_user DROP CONSTRAINT IF EXISTS individual_user_age_check;
ALTER TABLE individual_user ADD CONSTRAINT individual_user_age_check CHECK (age >= 18 AND age <= 100);
