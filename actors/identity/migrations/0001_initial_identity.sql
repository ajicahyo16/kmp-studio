CREATE TABLE identity_profiles (
    user_id TEXT PRIMARY KEY,
    anon_id TEXT NOT NULL,
    google_subject TEXT,
    username TEXT NOT NULL,
    avatar_character TEXT NOT NULL,
    avatar_background_hex TEXT NOT NULL
);

ALTER TABLE identity_profiles ADD COLUMN avatar_frame TEXT;

ALTER TABLE identity_profiles ADD COLUMN avatar_border TEXT;

ALTER TABLE identity_profiles ADD COLUMN points INTEGER NOT NULL DEFAULT 0 CHECK (points >= 0);

ALTER TABLE identity_profiles ADD COLUMN charm INTEGER NOT NULL DEFAULT 0 CHECK (charm >= 0);

ALTER TABLE identity_profiles ADD COLUMN coins INTEGER NOT NULL DEFAULT 0 CHECK (coins >= 0);

ALTER TABLE identity_profiles ADD COLUMN onboarding_completed INTEGER NOT NULL DEFAULT 0 CHECK (onboarding_completed IN (0, 1));

ALTER TABLE identity_profiles ADD COLUMN spin_claimed INTEGER NOT NULL DEFAULT 0 CHECK (spin_claimed IN (0, 1));

ALTER TABLE identity_profiles ADD COLUMN last_spin_reward INTEGER CHECK (last_spin_reward >= 0);

ALTER TABLE identity_profiles ADD COLUMN session_version INTEGER NOT NULL DEFAULT 1 CHECK (session_version > 0);

ALTER TABLE identity_profiles ADD COLUMN created_at INTEGER NOT NULL DEFAULT 0;

ALTER TABLE identity_profiles ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0;

CREATE UNIQUE INDEX identity_profiles_anon_id_uq ON identity_profiles (anon_id);

CREATE UNIQUE INDEX identity_profiles_google_subject_uq ON identity_profiles (google_subject);

CREATE INDEX identity_profiles_username_idx ON identity_profiles (username);
