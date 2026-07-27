SELECT
    follower_user_id AS userId,
    updated_at AS followedAt
FROM follow_states
WHERE following_user_id = :userId
  AND community_id = :partitionId
  AND active = 1
  AND (
      updated_at < :cursorUpdatedAt
      OR (updated_at = :cursorUpdatedAt AND follower_user_id < :cursorUserId)
  )
ORDER BY updated_at DESC, follower_user_id DESC
LIMIT 50;
