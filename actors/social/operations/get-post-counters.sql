SELECT
    p.post_id AS postId,
    (SELECT COUNT(*) FROM post_like_states x
        WHERE x.post_id = p.post_id
          AND x.community_id = :partitionId
          AND x.active = 1) AS likesCount,
    (SELECT COUNT(*) FROM comments x
        WHERE x.post_id = p.post_id
          AND x.community_id = :partitionId
          AND x.deleted_at IS NULL) AS commentsCount,
    (SELECT COUNT(*) FROM repost_states x
        WHERE x.post_id = p.post_id
          AND x.community_id = :partitionId
          AND x.active = 1) AS repostsCount
FROM posts p
WHERE p.post_id = :postId
  AND p.community_id = :partitionId
  AND p.deleted_at IS NULL;
