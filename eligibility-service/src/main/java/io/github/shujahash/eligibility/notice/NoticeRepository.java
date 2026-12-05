package io.github.shujahash.eligibility.notice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface NoticeRepository extends JpaRepository<Notice, UUID> {

    Optional<Notice> findByDeterminationId(UUID determinationId);

    boolean existsByDeterminationId(UUID determinationId);

    long countByDeterminationId(UUID determinationId);
}
