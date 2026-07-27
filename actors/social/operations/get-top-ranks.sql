SELECT
    users.user_id AS userId,
    (SELECT COUNT(*) FROM follow_states followers
        WHERE followers.following_user_id = users.user_id
          AND followers.community_id = :partitionId
          AND followers.active = 1) AS followersCount,
    (SELECT COUNT(*) FROM follow_states following
        WHERE following.follower_user_id = users.user_id
          AND following.community_id = :partitionId
          AND following.active = 1) AS followingCount,
    ((SELECT COUNT(*) FROM follow_states followers
        WHERE followers.following_user_id = users.user_id
          AND followers.community_id = :partitionId
          AND followers.active = 1) * 10)
      + (SELECT COUNT(*) FROM follow_states following
        WHERE following.follower_user_id = users.user_id
          AND following.community_id = :partitionId
          AND following.active = 1) AS socialScore
FROM (
    SELECT follower_user_id AS user_id
    FROM follow_states
    WHERE community_id = :partitionId AND active = 1
    UNION
    SELECT following_user_id AS user_id
    FROM follow_states
    WHERE community_id = :partitionId AND active = 1
) users
ORDER BY socialScore DESC, user_id ASC
LIMIT 20;
