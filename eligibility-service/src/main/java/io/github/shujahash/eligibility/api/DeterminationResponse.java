package io.github.shujahash.eligibility.api;

import io.github.shujahash.eligibility.persistence.DeterminationEntity;
import io.github.shujahash.eligibility.rules.Outcome;

import java.time.Instant;
import java.util.UUID;

public record DeterminationResponse(UUID id, String caseNumber, Outcome outcome, String reason, Instant createdAt) {

    static DeterminationResponse from(DeterminationEntity e) {
        return new DeterminationResponse(e.getId(), e.getCaseNumber(), e.getOutcome(), e.getReason(), e.getCreatedAt());
    }
}
