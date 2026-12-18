CREATE TABLE short_urls (
    id          BIGSERIAL PRIMARY KEY,
    code        VARCHAR(16)   NOT NULL UNIQUE,
    target_url  VARCHAR(2048) NOT NULL,
    hits        BIGINT        NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now()
);
