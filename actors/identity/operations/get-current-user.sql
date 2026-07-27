SELECT
    user_id AS userId,
    anon_id AS anonId,
    google_subject AS googleSubject,
    username,
    avatar_character AS avatarCharacter,
    avatar_frame AS avatarFrame,
    avatar_border AS avatarBorder,
    avatar_background_hex AS avatarBackgroundHex,
    points,
    charm,
    coins,
    onboarding_completed AS onboardingCompleted,
    spin_claimed AS spinClaimed,
    last_spin_reward AS lastSpinReward,
    session_version AS sessionVersion
FROM identity_profiles
WHERE user_id = :partitionId;
