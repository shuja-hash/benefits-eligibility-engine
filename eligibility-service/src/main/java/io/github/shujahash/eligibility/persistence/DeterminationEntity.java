package io.github.shujahash.eligibility.persistence;

import io.github.shujahash.eligibility.rules.Outcome;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "determination")
public class DeterminationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "case_number", nullable = false, unique = true, length = 20)
    private String caseNumber;

    @Column(name = "applicant_age", nullable = false)
    private int applicantAge;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Outcome outcome;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected DeterminationEntity() {
        // for JPA
    }

    public DeterminationEntity(String caseNumber, int applicantAge, Outcome outcome, String reason) {
        this.caseNumber = caseNumber;
        this.applicantAge = applicantAge;
        this.outcome = outcome;
        this.reason = reason;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getCaseNumber() { return caseNumber; }
    public int getApplicantAge() { return applicantAge; }
    public Outcome getOutcome() { return outcome; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
