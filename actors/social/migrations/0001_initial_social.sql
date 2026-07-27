CREATE TABLE posts (
    post_id TEXT PRIMARY KEY,
    community_id TEXT NOT NULL,
    author_user_id TEXT NOT NULL,
    content TEXT NOT NULL
);

ALTER TABLE posts ADD COLUMN original_post_id TEXT;
ALTER TABLE posts ADD COLUMN quote_text TEXT;
ALTER TABLE posts ADD COLUMN created_at INTEGER NOT NULL DEFAULT 0;
ALTER TABLE posts ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0;
ALTER TABLE posts ADD COLUMN deleted_at INTEGER;

CREATE INDEX posts_timeline_idx ON posts (created_at DESC, post_id DESC);
CREATE INDEX posts_author_idx ON posts (author_user_id, created_at DESC, post_id DESC);

CREATE TABLE post_threads (
    post_id TEXT NOT NULL,
    community_id TEXT NOT NULL,
    sequence_no INTEGER NOT NULL,
    content TEXT NOT NULL,
    PRIMARY KEY (post_id, sequence_no)
);

CREATE TABLE comments (
    comment_id TEXT PRIMARY KEY,
    community_id TEXT NOT NULL,
    post_id TEXT NOT NULL,
    author_user_id TEXT NOT NULL,
    content TEXT NOT NULL
);

ALTER TABLE comments ADD COLUMN parent_comment_id TEXT;
ALTER TABLE comments ADD COLUMN created_at INTEGER NOT NULL DEFAULT 0;
ALTER TABLE comments ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0;
ALTER TABLE comments ADD COLUMN deleted_at INTEGER;

CREATE INDEX comments_post_idx ON comments (post_id, created_at ASC, comment_id ASC);

CREATE TABLE post_like_states (
    post_id TEXT NOT NULL,
    community_id TEXT NOT NULL,
    user_id TEXT NOT NULL,
    active INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    PRIMARY KEY (post_id, user_id)
);

CREATE TABLE comment_like_states (
    comment_id TEXT NOT NULL,
    community_id TEXT NOT NULL,
    user_id TEXT NOT NULL,
    active INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    PRIMARY KEY (comment_id, user_id)
);

CREATE TABLE repost_states (
    post_id TEXT NOT NULL,
    community_id TEXT NOT NULL,
    user_id TEXT NOT NULL,
    active INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    PRIMARY KEY (post_id, user_id)
);

CREATE TABLE follow_states (
    community_id TEXT NOT NULL,
    follower_user_id TEXT NOT NULL,
    following_user_id TEXT NOT NULL,
    active INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    PRIMARY KEY (follower_user_id, following_user_id)
);

CREATE INDEX follow_states_following_idx
ON follow_states (following_user_id, active, updated_at DESC, follower_user_id DESC);
