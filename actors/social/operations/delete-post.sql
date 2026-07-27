UPDATE posts
SET deleted_at = :now, updated_at = :now
WHERE post_id = :postId
  AND author_user_id = :authorUserId
  AND community_id = :partitionId
  AND deleted_at IS NULL
RETURNING post_id AS postId, deleted_at AS deletedAt;
