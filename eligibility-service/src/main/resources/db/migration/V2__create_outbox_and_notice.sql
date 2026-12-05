CREATE TABLE outbox_event (
    id           UUID PRIMARY KEY,
    aggregate_id UUID          NOT NULL,
    event_type   VARCHAR(64)   NOT NULL,
    payload      VARCHAR(4000) NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    published_at TIMESTAMP WITH TIME ZONE
);

-- Only unpublished rows are polled, so index just those
CREATE INDEX idx_outbox_unpublished ON outbox_event (created_at) WHERE published_at IS NULL;

CREATE TABLE notice (
    id               UUID PRIMARY KEY,
    determination_id UUID        NOT NULL UNIQUE,
    notice_type      VARCHAR(32) NOT NULL,
    respond_by       DATE        NOT NULL,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL
);
