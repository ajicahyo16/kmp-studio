INSERT INTO comments (
    comment_id,
    community_id,
    post_id,
    parent_comment_id,
    author_user_id,
    content,
    created_at,
    updated_at
)
SELECT
    :commentId,
    :partitionId,
    :postId,
    NULLIF(:parentCommentId, ''),
    :authorUserId,
    :content,
    :now,
    :now
WHERE EXISTS (
    SELECT 1 FROM posts
    WHERE post_id = :postId
      AND community_id = :partitionId
      AND deleted_at IS NULL
)
AND (
    :parentCommentId = ''
    OR EXISTS (
        SELECT 1
        FROM comments
        WHERE comment_id = :parentCommentId
          AND community_id = :partitionId
          AND post_id = :postId
          AND deleted_at IS NULL
    )
)
RETURNING
    comment_id AS commentId,
    post_id AS postId,
    parent_comment_id AS parentCommentId,
    author_user_id AS authorUserId,
    content;
