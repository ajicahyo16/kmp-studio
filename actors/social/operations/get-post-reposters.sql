SELECT
    user_id AS userId,
    updated_at AS repostedAt
FROM repost_states
WHERE post_id = :postId
  AND community_id = :partitionId
  AND active = 1
  AND (
      updated_at < :cursorUpdatedAt
      OR (updated_at = :cursorUpdatedAt AND user_id < :cursorUserId)
  )
ORDER BY updated_at DESC, user_id DESC
LIMIT 50;
