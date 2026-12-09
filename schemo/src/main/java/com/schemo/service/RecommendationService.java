package com.schemo.service;

import com.schemo.entity.Recommendation;

import java.util.List;

/** Persists and retrieves eligibility results (Module 7). */
public interface RecommendationService {

    /** Re-runs the engine for the user, replaces stored results, returns them. */
    List<Recommendation> refreshForCurrentUser(String categoryFilter);

    /** Latest stored results, optionally filtered by scheme category. */
    List<Recommendation> latestForCurrentUser(String categoryFilter);

    long countByStatus(Long userId, com.schemo.entity.EligibilityStatus status);
}
