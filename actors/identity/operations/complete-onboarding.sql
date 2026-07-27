UPDATE identity_profiles
SET
    onboarding_completed = 1,
    updated_at = :now
WHERE user_id = :partitionId
RETURNING
    user_id AS userId,
    onboarding_completed AS onboardingCompleted;
