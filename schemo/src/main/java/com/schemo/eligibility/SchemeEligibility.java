package com.schemo.eligibility;

import com.schemo.entity.EligibilityStatus;

import java.util.List;

/**
 * Full evaluation outcome for one scheme: status plus every rule outcome,
 * so the UI can show reasons for both matches and rejections.
 */
public record SchemeEligibility(
        Long schemeId,
        String schemeCode,
        String schemeName,
        EligibilityStatus status,
        List<RuleOutcome> ruleOutcomes,
        List<String> reasons) {

    public static final String MISSING_SUFFIX =
            "Provide this in your profile to get a definite answer.";

    public List<EligibilityParam> missingParams() {
        return ruleOutcomes.stream()
                .filter(o -> o.outcome() == RuleOutcome.Outcome.SKIPPED)
                .map(RuleOutcome::param)
                .toList();
    }
}
