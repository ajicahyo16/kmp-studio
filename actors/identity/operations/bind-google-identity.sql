UPDATE identity_profiles
SET
    google_subject = :googleSubject,
    updated_at = :now
WHERE user_id = :partitionId
  AND (google_subject IS NULL OR google_subject = :googleSubject)
RETURNING
    user_id AS userId,
    google_subject AS googleSubject,
    session_version AS sessionVersion;
