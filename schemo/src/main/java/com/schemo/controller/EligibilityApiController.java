package com.schemo.controller;

import com.schemo.dto.EligibilityCheckRequest;
import com.schemo.dto.EligibilityCheckResponse;
import com.schemo.eligibility.SchemeEligibility;
import com.schemo.service.EligibilityService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * POST /api/eligibility/check — the core engine endpoint.
 * Uses the authenticated user's saved profile merged with any ad-hoc
 * facts in the request body.
 */
@RestController
@RequestMapping("/api/eligibility")
public class EligibilityApiController {

    private final EligibilityService eligibilityService;

    public EligibilityApiController(EligibilityService eligibilityService) {
        this.eligibilityService = eligibilityService;
    }

    @PostMapping("/check")
    public List<EligibilityCheckResponse> check(@Valid @RequestBody EligibilityCheckRequest request) {
        return eligibilityService.checkForCurrentUser(request).stream()
                .map(EligibilityCheckResponse::from)
                .toList();
    }

    /** Public ad-hoc check (landing page quick checker) without an account. */
    @PostMapping("/quick-check")
    public List<EligibilityCheckResponse> quickCheck(@Valid @RequestBody EligibilityCheckRequest request) {
        List<SchemeEligibility> results = eligibilityService.checkWithFacts(request);
        return results.stream().map(EligibilityCheckResponse::from).toList();
    }
}
