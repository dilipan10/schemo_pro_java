package com.schemo.entity;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * A stored user question + assistant answer (Gemini chat or
 * eligibility explanations), kept for history and audit.
 */
@Entity
@Table(name = "user_responses", indexes = {
        @Index(name = "idx_response_user", columnList = "user_id"),
        @Index(name = "idx_response_created", columnList = "created_at")
})
public class UserResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() { createdAt = Instant.now(); }

    public Long getId() { return id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public Instant getCreatedAt() { return createdAt; }
}
