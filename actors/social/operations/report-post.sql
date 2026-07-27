INSERT INTO post_reports (
    report_id,
    community_id,
    post_id,
    reporter_user_id,
    reason,
    created_at
)
SELECT
    :reportId,
    :partitionId,
    :postId,
    :reporterUserId,
    :reason,
    :now
WHERE EXISTS (
    SELECT 1
    FROM posts
    WHERE post_id = :postId
      AND community_id = :partitionId
      AND author_user_id <> :reporterUserId
      AND deleted_at IS NULL
)
ON CONFLICT(post_id, reporter_user_id) DO UPDATE SET
    reason = excluded.reason,
    created_at = excluded.created_at
RETURNING
    report_id AS reportId,
    post_id AS postId,
    reporter_user_id AS reporterUserId;
