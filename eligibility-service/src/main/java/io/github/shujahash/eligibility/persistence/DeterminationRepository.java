package io.github.shujahash.eligibility.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DeterminationRepository extends JpaRepository<DeterminationEntity, UUID> {
}
