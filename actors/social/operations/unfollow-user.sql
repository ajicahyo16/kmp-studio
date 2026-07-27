UPDATE follow_states
SET active = 0, updated_at = :now
WHERE follower_user_id = :followerUserId
  AND following_user_id = :followingUserId
  AND community_id = :partitionId
RETURNING
    follower_user_id AS followerUserId,
    following_user_id AS followingUserId,
    active AS following;
