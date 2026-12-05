package io.github.shujahash.eligibility.api;

import io.github.shujahash.eligibility.persistence.DeterminationEntity;
import io.github.shujahash.eligibility.persistence.DeterminationRepository;
import io.github.shujahash.eligibility.rules.Determination;
import io.github.shujahash.eligibility.rules.EligibilityEngine;
import io.github.shujahash.eligibility.rules.StatePolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class DeterminationService {

    private final EligibilityEngine engine;
    private final StatePolicy policy;
    private final DeterminationRepository repository;

    public DeterminationService(EligibilityEngine engine, StatePolicy policy,
                                DeterminationRepository repository) {
        this.engine = engine;
        this.policy = policy;
        this.repository = repository;
    }

    @Transactional
    public DeterminationResponse determine(DeterminationRequest request) {
        Determination result = engine.determine(request.toApplicant(), policy);
        DeterminationEntity saved = repository.save(
                new DeterminationEntity(request.age(), result.outcome(), result.reason()));
        return DeterminationResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public Optional<DeterminationResponse> find(UUID id) {
        return repository.findById(id).map(DeterminationResponse::from);
    }
}
