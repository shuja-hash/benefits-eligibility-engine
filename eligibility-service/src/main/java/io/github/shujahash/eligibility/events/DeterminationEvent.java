package io.github.shujahash.eligibility.events;

import io.github.shujahash.eligibility.rules.Outcome;

import java.time.Instant;
import java.util.UUID;

public record DeterminationEvent(UUID determinationId, Outcome outcome, String reason, Instant occurredAt) {
    public static final String TYPE = "DeterminationMade";
}
