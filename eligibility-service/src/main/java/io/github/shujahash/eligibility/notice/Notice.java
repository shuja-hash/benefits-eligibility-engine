package io.github.shujahash.eligibility.notice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "notice")
public class Notice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "determination_id", nullable = false, unique = true)
    private UUID determinationId;

    @Column(name = "notice_type", nullable = false, length = 32)
    private String noticeType;

    @Column(name = "respond_by", nullable = false)
    private LocalDate respondBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Notice() {
        // for JPA
    }

    public Notice(UUID determinationId, String noticeType, LocalDate respondBy) {
        this.determinationId = determinationId;
        this.noticeType = noticeType;
        this.respondBy = respondBy;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getDeterminationId() { return determinationId; }
    public String getNoticeType() { return noticeType; }
    public LocalDate getRespondBy() { return respondBy; }
    public Instant getCreatedAt() { return createdAt; }
}
