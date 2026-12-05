package io.github.shujahash.eligibility.notice;

import io.github.shujahash.eligibility.events.DeterminationEvent;
import io.github.shujahash.eligibility.rules.Outcome;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Service
public class NoticeService {

    static final String VERIFICATION_REQUEST = "VERIFICATION_REQUEST";
    static final int RESPONSE_DAYS = 30;

    private final NoticeRepository repository;

    public NoticeService(NoticeRepository repository) {
        this.repository = repository;
    }

    /** Idempotent: the same event delivered twice creates only one notice. */
    @Transactional
    public void handle(DeterminationEvent event) {
        if (event.outcome() != Outcome.PENDING_VERIFICATION) {
            return;
        }
        if (repository.existsByDeterminationId(event.determinationId())) {
            return;
        }
        // Due date comes from the event time, so replaying the event gives the same answer
        LocalDate respondBy = LocalDate.ofInstant(event.occurredAt(), ZoneOffset.UTC).plusDays(RESPONSE_DAYS);
        repository.save(new Notice(event.determinationId(), VERIFICATION_REQUEST, respondBy));
    }

    @Transactional(readOnly = true)
    public Optional<NoticeResponse> findForDetermination(UUID determinationId) {
        return repository.findByDeterminationId(determinationId).map(NoticeResponse::from);
    }
}
