INSERT INTO identity_profiles (
    user_id,
    anon_id,
    username,
    avatar_character,
    avatar_background_hex,
    created_at,
    updated_at
)
VALUES (
    :partitionId,
    :anonId,
    :username,
    :avatarCharacter,
    :avatarBackgroundHex,
    :now,
    :now
)
RETURNING
    user_id AS userId,
    anon_id AS anonId,
    username,
    coins,
    onboarding_completed AS onboardingCompleted;
