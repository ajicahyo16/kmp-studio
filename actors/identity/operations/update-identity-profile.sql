UPDATE identity_profiles
SET
    username = :username,
    avatar_character = :avatarCharacter,
    avatar_frame = :avatarFrame,
    avatar_border = :avatarBorder,
    avatar_background_hex = :avatarBackgroundHex,
    updated_at = :now
WHERE user_id = :partitionId
RETURNING
    user_id AS userId,
    username,
    avatar_character AS avatarCharacter,
    avatar_frame AS avatarFrame,
    avatar_border AS avatarBorder,
    avatar_background_hex AS avatarBackgroundHex;
