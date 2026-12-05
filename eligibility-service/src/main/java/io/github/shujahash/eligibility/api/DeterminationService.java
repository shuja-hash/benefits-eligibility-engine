package io.github.shujahash.eligibility.api;

import io.github.shujahash.eligibility.events.DeterminationEvent;
import io.github.shujahash.eligibility.events.OutboxEvent;
import io.github.shujahash.eligibility.events.OutboxRepository;
import io.github.shujahash.eligibility.persistence.CaseNumbers;
import io.github.shujahash.eligibility.persistence.DeterminationEntity;
import io.github.shujahash.eligibility.persistence.DeterminationRepository;
import io.github.shujahash.eligibility.rules.Determination;
import io.github.shujahash.eligibility.rules.EligibilityEngine;
import io.github.shujahash.eligibility.rules.StatePolicy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Year;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DeterminationService {

    static final int MAX_PAGE_SIZE = 100;

    private final EligibilityEngine engine;
    private final StatePolicy policy;
    private final DeterminationRepository repository;
    private final OutboxRepository outbox;
    private final JsonMapper jsonMapper;

    public DeterminationService(EligibilityEngine engine, StatePolicy policy,
                                DeterminationRepository repository, OutboxRepository outbox,
                                JsonMapper jsonMapper) {
        this.engine = engine;
        this.policy = policy;
        this.repository = repository;
        this.outbox = outbox;
        this.jsonMapper = jsonMapper;
    }

    /** Saves the determination and its event in ONE transaction: both commit or neither does. */
    @Transactional
    public DeterminationResponse determine(DeterminationRequest request) {
        Determination result = engine.determine(request.toApplicant(), policy);
        DeterminationEntity saved = repository.save(
                new DeterminationEntity(nextCaseNumber(), request.age(), result.outcome(), result.reason()));

        DeterminationEvent event = new DeterminationEvent(
                saved.getId(), saved.getOutcome(), saved.getReason(), saved.getCreatedAt());
        outbox.save(new OutboxEvent(saved.getId(), DeterminationEvent.TYPE, jsonMapper.writeValueAsString(event)));

        return DeterminationResponse.from(saved);
    }

    private String nextCaseNumber() {
        return CaseNumbers.format(Year.now(ZoneOffset.UTC).getValue(), repository.nextCaseSequence());
    }

    @Transactional(readOnly = true)
    public Optional<DeterminationResponse> find(UUID id) {
        return repository.findById(id).map(DeterminationResponse::from);
    }

    /** Newest first; page size is clamped to 1..100 so a client can't ask for the whole table. */
    @Transactional(readOnly = true)
    public List<DeterminationResponse> recent(int limit) {
        int size = Math.min(Math.max(limit, 1), MAX_PAGE_SIZE);
        return repository.findAll(PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(DeterminationResponse::from)
                .getContent();
    }
}
