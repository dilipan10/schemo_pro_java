package com.schemo.entity;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Persisted result of one eligibility evaluation for one user and scheme.
 * Reasons (eligible/ineligible/missing-info) are stored as JSON text
 * so the dashboard and export can render them without recomputation.
 */
@Entity
@Table(name = "recommendations", indexes = {
        @Index(name = "idx_rec_user", columnList = "user_id"),
        @Index(name = "idx_rec_scheme", columnList = "scheme_id"),
        @Index(name = "idx_rec_created", columnList = "created_at")
})
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scheme_id", nullable = false)
    private Scheme scheme;

    /** ELIGIBLE / NOT_ELIGIBLE / NEEDS_MORE_INFORMATION. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EligibilityStatus status;

    @Column(columnDefinition = "JSON")
    private String reasons;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() { createdAt = Instant.now(); }

    public Long getId() { return id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Scheme getScheme() { return scheme; }
    public void setScheme(Scheme scheme) { this.scheme = scheme; }

    public EligibilityStatus getStatus() { return status; }
    public void setStatus(EligibilityStatus status) { this.status = status; }

    public String getReasons() { return reasons; }
    public void setReasons(String reasons) { this.reasons = reasons; }

    public Instant getCreatedAt() { return createdAt; }
}
