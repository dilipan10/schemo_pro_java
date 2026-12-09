package com.schemo.entity;

import jakarta.persistence.*;

import java.time.Instant;

/** A scheme bookmarked by a user. Private to that user. */
@Entity
@Table(name = "saved_schemes",
       uniqueConstraints = @UniqueConstraint(name = "uk_saved_user_scheme",
               columnNames = {"user_id", "scheme_id"}))
public class SavedScheme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scheme_id", nullable = false)
    private Scheme scheme;

    @Column(name = "saved_at", nullable = false, updatable = false)
    private Instant savedAt;

    @PrePersist
    void onCreate() { savedAt = Instant.now(); }

    public Long getId() { return id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Scheme getScheme() { return scheme; }
    public void setScheme(Scheme scheme) { this.scheme = scheme; }

    public Instant getSavedAt() { return savedAt; }
}
