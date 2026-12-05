CREATE TABLE determination (
    id            UUID PRIMARY KEY,
    applicant_age INTEGER      NOT NULL,
    outcome       VARCHAR(32)  NOT NULL,
    reason        VARCHAR(500) NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_determination_outcome ON determination (outcome);
