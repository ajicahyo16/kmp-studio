SELECT
    c.comment_id AS commentId,
    c.parent_comment_id AS parentCommentId,
    c.author_user_id AS authorUserId,
    c.content,
    c.created_at AS createdAt,
    (SELECT COUNT(*) FROM comment_like_states x
        WHERE x.comment_id = c.comment_id
          AND x.community_id = :partitionId
          AND x.active = 1) AS likesCount,
    COALESCE(cl.active, 0) AS likedByViewer
FROM comments c
LEFT JOIN comment_like_states cl
    ON cl.comment_id = c.comment_id AND cl.user_id = :viewerUserId
WHERE c.post_id = :postId
  AND c.community_id = :partitionId
  AND c.deleted_at IS NULL
  AND c.created_at <= :snapshotAt
  AND (
      c.created_at < :cursorCreatedAt
      OR (c.created_at = :cursorCreatedAt AND c.comment_id < :cursorCommentId)
  )
ORDER BY c.created_at DESC, c.comment_id DESC
LIMIT 21;
