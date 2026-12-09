package com.schemo.dto;

import com.schemo.eligibility.RuleOutcome;
import com.schemo.eligibility.SchemeEligibility;

import java.util.List;

/** One scheme's evaluation as returned by the API. */
public record EligibilityCheckResponse(
        Long schemeId,
        String schemeCode,
        String schemeName,
        String status,
        List<String> reasons,
        List<MissingParam> missingParams
) {
    public record MissingParam(String param, String label) {}

    public static EligibilityCheckResponse from(SchemeEligibility e) {
        return new EligibilityCheckResponse(
                e.schemeId(), e.schemeCode(), e.schemeName(), e.status().name(),
                e.reasons(),
                e.missingParams().stream()
                        .map(p -> new MissingParam(p.name(), p.label)).toList());
    }
}
