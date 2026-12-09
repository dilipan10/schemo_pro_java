package com.schemo.service;

import com.schemo.dto.EligibilityCheckRequest;
import com.schemo.eligibility.ProfileFacts;
import com.schemo.eligibility.SchemeEligibility;

import java.util.List;

/**
 * Orchestrates eligibility evaluation (Module 6/7). Delegates all decisions
 * to the EligibilityEngine and supplies it with scheme + profile data.
 */
public interface EligibilityService {

    /** Checks the given (or all) schemes for the currently authenticated user. */
    List<SchemeEligibility> checkForCurrentUser(EligibilityCheckRequest request);

    /** Ad-hoc check using facts supplied in the request (no login required context). */
    List<SchemeEligibility> checkWithFacts(EligibilityCheckRequest request);
}
