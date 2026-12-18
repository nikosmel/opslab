-- One row per click. PRIVACY: no IP address and no full referrer URL are stored.
CREATE TABLE clicks (
    id            BIGSERIAL    PRIMARY KEY,
    code          VARCHAR(16)  NOT NULL,
    clicked_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    browser       VARCHAR(32)  NOT NULL,
    device        VARCHAR(16)  NOT NULL,
    referrer_host VARCHAR(255)              -- NULL = direct (no referrer)
);
-- Dashboard queries filter by time, so index it.
CREATE INDEX idx_clicks_clicked_at ON clicks (clicked_at);
CREATE INDEX idx_clicks_code ON clicks (code);
