INSERT INTO follow_states (
    community_id,
    follower_user_id,
    following_user_id,
    active,
    updated_at
)
VALUES (:partitionId, :followerUserId, :followingUserId, 1, :now)
ON CONFLICT (follower_user_id, following_user_id) DO UPDATE SET
    active = 1,
    updated_at = excluded.updated_at
RETURNING
    follower_user_id AS followerUserId,
    following_user_id AS followingUserId,
    active AS following;
