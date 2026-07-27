INSERT INTO comment_like_states (comment_id, community_id, user_id, active, updated_at)
VALUES (:commentId, :partitionId, :userId, :liked, :now)
ON CONFLICT (comment_id, user_id) DO UPDATE SET
    active = excluded.active,
    updated_at = excluded.updated_at
RETURNING comment_id AS commentId, user_id AS userId, active AS liked;
