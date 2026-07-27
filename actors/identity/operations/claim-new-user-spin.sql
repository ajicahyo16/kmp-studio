UPDATE identity_profiles
SET
    last_spin_reward = CASE
        WHEN (:now % 10) < 4 THEN 0
        WHEN (:now % 10) < 7 THEN 2
        WHEN (:now % 10) < 9 THEN 3
        ELSE 5
    END,
    coins = coins + CASE
        WHEN (:now % 10) < 4 THEN 0
        WHEN (:now % 10) < 7 THEN 2
        WHEN (:now % 10) < 9 THEN 3
        ELSE 5
    END,
    spin_claimed = 1,
    updated_at = :now
WHERE user_id = :partitionId
  AND spin_claimed = 0
RETURNING
    user_id AS userId,
    last_spin_reward AS rewardCoins,
    coins,
    spin_claimed AS spinClaimed;
