package com.schemo.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.schemo.dto.EligibilityCheckRequest;
import com.schemo.entity.EligibilityStatus;
import com.schemo.entity.Recommendation;
import com.schemo.entity.Scheme;
import com.schemo.entity.User;
import com.schemo.eligibility.SchemeEligibility;
import com.schemo.repository.RecommendationRepository;
import com.schemo.repository.SchemeRepository;
import com.schemo.service.EligibilityService;
import com.schemo.service.RecommendationService;
import com.schemo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Bridges the engine and persistence: runs an eligibility pass, stores the
 * outcome per scheme (status + reasons as JSON), and serves stored results
 * to the dashboard, recommendations page and exports.
 */
@Service
public class RecommendationServiceImpl implements RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationServiceImpl.class);

    private final RecommendationRepository recommendationRepository;
    private final SchemeRepository schemeRepository;
    private final EligibilityService eligibilityService;
    private final UserService userService;
    private final ObjectMapper objectMapper;

    public RecommendationServiceImpl(RecommendationRepository recommendationRepository,
                                     SchemeRepository schemeRepository,
                                     EligibilityService eligibilityService,
                                     UserService userService,
                                     ObjectMapper objectMapper) {
        this.recommendationRepository = recommendationRepository;
        this.schemeRepository = schemeRepository;
        this.eligibilityService = eligibilityService;
        this.userService = userService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public List<Recommendation> refreshForCurrentUser(String categoryFilter) {
        User user = requireUser();

        List<SchemeEligibility> results = eligibilityService
                .checkForCurrentUser(new EligibilityCheckRequest(null, null, null, null, null, null, null, null, null, null));

        // Replace the previous pass so results always reflect the current profile.
        recommendationRepository.deleteByUserId(user.getId());

        for (SchemeEligibility e : results) {
            Scheme scheme = schemeRepository.getReferenceById(e.schemeId());
            Recommendation rec = new Recommendation();
            rec.setUser(user);
            rec.setScheme(scheme);
            rec.setStatus(e.status());
            rec.setReasons(toJson(e));
            recommendationRepository.save(rec);
        }

        return latestForCurrentUser(categoryFilter);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Recommendation> latestForCurrentUser(String categoryFilter) {
        User user = requireUser();
        List<Recommendation> all = recommendationRepository.findByUserIdWithScheme(user.getId());
        if (categoryFilter == null || categoryFilter.isBlank()) return all;

        return all.stream()
                .filter(r -> categoryFilter.equalsIgnoreCase(r.getScheme().getCategory()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(Long userId, EligibilityStatus status) {
        return recommendationRepository.countByUserIdAndStatus(userId, status);
    }

    private User requireUser() {
        User user = userService.currentUser();
        if (user == null) throw new IllegalStateException("Not authenticated.");
        return user;
    }

    private String toJson(SchemeEligibility e) {
        try {
            return objectMapper.writeValueAsString(java.util.Map.of(
                    "status", e.status().name(),
                    "reasons", e.reasons()));
        } catch (Exception ex) {
            log.warn("Could not serialise reasons for {}", e.schemeCode(), ex);
            return "{\"status\":\"" + e.status().name() + "\"}";
        }
    }
}
