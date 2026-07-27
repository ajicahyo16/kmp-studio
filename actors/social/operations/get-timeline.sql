SELECT
    p.post_id AS postId,
    p.author_user_id AS authorUserId,
    p.content,
    p.original_post_id AS originalPostId,
    p.quote_text AS quoteText,
    p.created_at AS createdAt,
    (SELECT COUNT(*) FROM post_like_states x
        WHERE x.post_id = p.post_id AND x.community_id = :partitionId AND x.active = 1) AS likesCount,
    (SELECT COUNT(*) FROM comments x
        WHERE x.post_id = p.post_id AND x.community_id = :partitionId AND x.deleted_at IS NULL) AS commentsCount,
    (SELECT COUNT(*) FROM repost_states x
        WHERE x.post_id = p.post_id AND x.community_id = :partitionId AND x.active = 1) AS repostsCount,
    COALESCE(pl.active, 0) AS likedByViewer,
    COALESCE(rs.active, 0) AS repostedByViewer
FROM posts p
LEFT JOIN post_like_states pl
    ON pl.post_id = p.post_id AND pl.user_id = :viewerUserId
LEFT JOIN repost_states rs
    ON rs.post_id = p.post_id AND rs.user_id = :viewerUserId
WHERE p.deleted_at IS NULL
  AND p.community_id = :partitionId
  AND (
      p.created_at < :cursorCreatedAt
      OR (p.created_at = :cursorCreatedAt AND p.post_id < :cursorPostId)
  )
ORDER BY p.created_at DESC, p.post_id DESC
LIMIT 30;
