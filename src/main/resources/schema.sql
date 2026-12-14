CREATE TABLE IF NOT EXISTS topics (
    id       SERIAL PRIMARY KEY,
    name     TEXT NOT NULL UNIQUE,
    position INT  NOT NULL
);

CREATE TABLE IF NOT EXISTS words (
    id           SERIAL PRIMARY KEY,
    topic_id     INT  NOT NULL REFERENCES topics(id) ON DELETE CASCADE,
    position     INT  NOT NULL,
    foreign_word TEXT NOT NULL,
    translation  TEXT NOT NULL,
    UNIQUE (topic_id, position)
);

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS topic_progress (
    user_id       BIGINT NOT NULL REFERENCES users(id)  ON DELETE CASCADE,
    topic_id      INT    NOT NULL REFERENCES topics(id) ON DELETE CASCADE,
    passed_blocks INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (user_id, topic_id)
);

CREATE TABLE IF NOT EXISTS test_results (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    label      TEXT        NOT NULL,
    correct    INT         NOT NULL,
    total      INT         NOT NULL,
    passed     BOOLEAN     NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_results_user ON test_results(user_id, id);
