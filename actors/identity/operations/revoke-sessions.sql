UPDATE identity_profiles
SET
    session_version = session_version + 1,
    updated_at = :now
WHERE user_id = :partitionId
RETURNING
    user_id AS userId,
    session_version AS sessionVersion;
