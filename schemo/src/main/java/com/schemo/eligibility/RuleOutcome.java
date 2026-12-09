package com.schemo.eligibility;

/**
 * Result of evaluating a single eligibility rule.
 * SKIPPED is used when the profile lacks the data the rule needs —
 * missing information never counts as a failure.
 */
public record RuleOutcome(EligibilityParam param, String ruleValue, Outcome outcome, String message) {

    public enum Outcome { PASSED, FAILED, SKIPPED }
}
