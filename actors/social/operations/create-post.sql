INSERT INTO posts (
    post_id,
    community_id,
    author_user_id,
    content,
    original_post_id,
    quote_text,
    created_at,
    updated_at
)
VALUES (
    :postId,
    :partitionId,
    :authorUserId,
    :content,
    NULLIF(:originalPostId, ''),
    NULLIF(:quoteText, ''),
    :now,
    :now
)
RETURNING
    post_id AS postId,
    author_user_id AS authorUserId,
    content;
