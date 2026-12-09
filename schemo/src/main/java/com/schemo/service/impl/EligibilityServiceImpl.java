package com.schemo.service.impl;

import com.schemo.dto.EligibilityCheckRequest;
import com.schemo.eligibility.EligibilityEngine;
import com.schemo.eligibility.ProfileFacts;
import com.schemo.eligibility.SchemeEligibility;
import com.schemo.entity.Scheme;
import com.schemo.entity.User;
import com.schemo.entity.UserProfile;
import com.schemo.repository.SchemeRepository;
import com.schemo.service.EligibilityService;
import com.schemo.service.ProfileService;
import com.schemo.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Runs the rule engine across the active catalogue for a user.
 * Never decides anything itself — the engine is the single authority.
 */
@Service
public class EligibilityServiceImpl implements EligibilityService {

    private final EligibilityEngine engine;
    private final SchemeRepository schemeRepository;
    private final UserService userService;
    private final ProfileService profileService;

    public EligibilityServiceImpl(EligibilityEngine engine, SchemeRepository schemeRepository,
                                  UserService userService, ProfileService profileService) {
        this.engine = engine;
        this.schemeRepository = schemeRepository;
        this.userService = userService;
        this.profileService = profileService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SchemeEligibility> checkForCurrentUser(EligibilityCheckRequest request) {
        User user = userService.currentUser();
        if (user == null) throw new IllegalStateException("Not authenticated.");

        UserProfile profile = profileService.getOrCreate(user.getId());
        ProfileFacts facts = request != null && request.hasAnyFact()
                ? merge(ProfileFacts.from(profile), request)
                : ProfileFacts.from(profile);

        return schemes(request).stream()
                .map(s -> engine.evaluate(s, facts))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SchemeEligibility> checkWithFacts(EligibilityCheckRequest request) {
        ProfileFacts facts = new ProfileFacts(
                request.age(), request.annualFamilyIncome(), request.gender(), request.state(),
                request.occupation(), request.educationQualification(), request.employmentStatus(),
                request.socialCategory(), request.hasDisability());

        return schemes(request).stream()
                .map(s -> engine.evaluate(s, facts))
                .toList();
    }

    private List<Scheme> schemes(EligibilityCheckRequest request) {
        if (request != null && request.schemeId() != null) {
            return List.of(schemeRepository.findByIdWithRules(request.schemeId())
                    .orElseThrow(() -> new com.schemo.exception.ResourceNotFoundException(
                            "Scheme not found: " + request.schemeId())));
        }
        return schemeRepository.findAllActiveWithRules();
    }

    /** Ad-hoc values override the saved profile; missing ones stay missing. */
    private ProfileFacts merge(ProfileFacts base, EligibilityCheckRequest r) {
        return new ProfileFacts(
                r.age() != null ? r.age() : base.age(),
                r.annualFamilyIncome() != null ? r.annualFamilyIncome() : base.annualFamilyIncome(),
                r.gender() != null && !r.gender().isBlank() ? r.gender().toUpperCase() : base.gender(),
                r.state() != null && !r.state().isBlank() ? r.state() : base.state(),
                r.occupation() != null && !r.occupation().isBlank() ? r.occupation() : base.occupation(),
                r.educationQualification() != null && !r.educationQualification().isBlank()
                        ? r.educationQualification() : base.education(),
                r.employmentStatus() != null && !r.employmentStatus().isBlank()
                        ? r.employmentStatus() : base.employment(),
                r.socialCategory() != null && !r.socialCategory().isBlank()
                        ? r.socialCategory().toUpperCase() : base.socialCategory(),
                r.hasDisability() != null ? r.hasDisability() : base.hasDisability());
    }
}
