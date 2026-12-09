package com.schemo.eligibility;

import com.schemo.entity.EligibilityRule;
import com.schemo.entity.EligibilityStatus;
import com.schemo.entity.Scheme;
import com.schemo.entity.UserProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The authoritative eligibility decision maker (Module 6).
 *
 * For every scheme rule:
 *   - unknown param  -> SKIPPED (logged; admin data issue)
 *   - missing fact    -> SKIPPED (user can still complete profile later)
 *   - fact + rule     -> PASSED / FAILED via RuleEvaluator
 *
 * Aggregation:
 *   any FAILED  -> NOT_ELIGIBLE
 *   else any SKIPPED -> NEEDS_MORE_INFORMATION
 *   else -> ELIGIBLE
 *
 * The Gemini AI assistant is NEVER part of this path.
 */
@Component
public class EligibilityEngine {

    private static final Logger log = LoggerFactory.getLogger(EligibilityEngine.class);

    private final RuleEvaluator ruleEvaluator;

    public EligibilityEngine(RuleEvaluator ruleEvaluator) {
        this.ruleEvaluator = ruleEvaluator;
    }

    public SchemeEligibility evaluate(Scheme scheme, UserProfile profile) {
        return evaluate(scheme, ProfileFacts.from(profile));
    }

    public SchemeEligibility evaluate(Scheme scheme, ProfileFacts facts) {
        List<RuleOutcome> outcomes = new ArrayList<>();

        for (EligibilityRule rule : scheme.getEligibilityRules()) {
            var param = ruleEvaluator.parseParam(rule);
            if (param.isEmpty()) {
                log.warn("Scheme {} has unknown rule param '{}'", scheme.getCode(), rule.getParam());
                continue; // admin data issue — do not penalise the user
            }
            var fact = facts.factFor(param.get());

            if (fact.isEmpty()) {
                outcomes.add(new RuleOutcome(param.get(), rule.getValue(),
                        RuleOutcome.Outcome.SKIPPED,
                        "Your " + param.get().label + " is not on your profile yet. " + SchemeEligibility.MISSING_SUFFIX));
            } else if (ruleEvaluator.satisfies(rule, fact.get())) {
                outcomes.add(new RuleOutcome(param.get(), rule.getValue(),
                        RuleOutcome.Outcome.PASSED,
                        describePassed(rule, param.get())));
            } else {
                outcomes.add(new RuleOutcome(param.get(), rule.getValue(),
                        RuleOutcome.Outcome.FAILED,
                        describeFailed(rule, param.get())));
            }
        }

        return buildResult(scheme, outcomes);
    }

    private SchemeEligibility buildResult(Scheme scheme, List<RuleOutcome> outcomes) {
        boolean anyFailed = outcomes.stream().anyMatch(o -> o.outcome() == RuleOutcome.Outcome.FAILED);
        boolean anySkipped = outcomes.stream().anyMatch(o -> o.outcome() == RuleOutcome.Outcome.SKIPPED);

        EligibilityStatus status = anyFailed ? EligibilityStatus.NOT_ELIGIBLE
                : anySkipped ? EligibilityStatus.NEEDS_MORE_INFORMATION
                : EligibilityStatus.ELIGIBLE;

        List<String> reasons = new ArrayList<>();
        if (status == EligibilityStatus.ELIGIBLE) {
            reasons.add("You meet all recorded eligibility conditions for this scheme.");
        } else if (status == EligibilityStatus.NOT_ELIGIBLE) {
            reasons.add("One or more eligibility conditions are not met.");
        } else {
            reasons.add("You have not been rejected — some required details are missing from your profile.");
        }
        outcomes.forEach(o -> reasons.add(o.message()));

        return new SchemeEligibility(scheme.getId(), scheme.getCode(), scheme.getName(), status, outcomes, reasons);
    }

    private String describePassed(EligibilityRule rule, EligibilityParam param) {
        String base = "Your " + param.label + " matches this scheme's requirement";
        return rule.getDescription() != null && !rule.getDescription().isBlank()
                ? rule.getDescription()
                : base + ".";
    }

    private String describeFailed(EligibilityRule rule, EligibilityParam param) {
        String base = "This scheme requires a different " + param.label
                + " (expected: " + rule.getValue() + ").";
        return rule.getDescription() != null && !rule.getDescription().isBlank()
                ? rule.getDescription() + " (Expected: " + rule.getValue() + ".)"
                : base;
    }
}
