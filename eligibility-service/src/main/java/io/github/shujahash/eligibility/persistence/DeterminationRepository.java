package io.github.shujahash.eligibility.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface DeterminationRepository extends JpaRepository<DeterminationEntity, UUID> {

    /** Postgres sequences never hand out the same value twice, even under concurrent requests. */
    @Query(value = "SELECT nextval('case_number_seq')", nativeQuery = true)
    long nextCaseSequence();
}
