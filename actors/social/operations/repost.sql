INSERT INTO repost_states (post_id, community_id, user_id, active, updated_at)
VALUES (:postId, :partitionId, :userId, :reposted, :now)
ON CONFLICT (post_id, user_id) DO UPDATE SET
    active = excluded.active,
    updated_at = excluded.updated_at
RETURNING post_id AS postId, user_id AS userId, active AS reposted;
