SELECT
    'post' AS itemType,
    p.post_id AS itemId,
    NULL AS parentCommentId,
    p.author_user_id AS authorUserId,
    p.content,
    p.created_at AS createdAt,
    (SELECT COUNT(*) FROM post_like_states x
        WHERE x.post_id = p.post_id AND x.community_id = :partitionId AND x.active = 1) AS likesCount,
    (SELECT COUNT(*) FROM comments x
        WHERE x.post_id = p.post_id AND x.community_id = :partitionId AND x.deleted_at IS NULL) AS commentsCount,
    (SELECT COUNT(*) FROM repost_states x
        WHERE x.post_id = p.post_id AND x.community_id = :partitionId AND x.active = 1) AS repostsCount,
    COALESCE(pl.active, 0) AS likedByViewer
FROM posts p
LEFT JOIN post_like_states pl
    ON pl.post_id = p.post_id AND pl.user_id = :viewerUserId
WHERE p.post_id = :postId
  AND p.community_id = :partitionId
  AND p.deleted_at IS NULL
UNION ALL
SELECT
    'comment' AS itemType,
    c.comment_id AS itemId,
    c.parent_comment_id AS parentCommentId,
    c.author_user_id AS authorUserId,
    c.content,
    c.created_at AS createdAt,
    (SELECT COUNT(*) FROM comment_like_states x
        WHERE x.comment_id = c.comment_id AND x.community_id = :partitionId AND x.active = 1) AS likesCount,
    0 AS commentsCount,
    0 AS repostsCount,
    COALESCE(cl.active, 0) AS likedByViewer
FROM comments c
LEFT JOIN comment_like_states cl
    ON cl.comment_id = c.comment_id AND cl.user_id = :viewerUserId
WHERE c.post_id = :postId
  AND c.community_id = :partitionId
  AND c.deleted_at IS NULL
ORDER BY createdAt ASC, itemId ASC;
