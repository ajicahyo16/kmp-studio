CREATE TABLE post_reports (
    report_id TEXT PRIMARY KEY,
    community_id TEXT NOT NULL,
    post_id TEXT NOT NULL,
    reporter_user_id TEXT NOT NULL,
    reason TEXT NOT NULL,
    created_at INTEGER NOT NULL
);

CREATE UNIQUE INDEX post_reports_reporter_idx
ON post_reports (post_id, reporter_user_id);
