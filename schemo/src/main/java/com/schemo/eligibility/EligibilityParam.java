package com.schemo.eligibility;

import java.util.Optional;

/**
 * The profile field a rule inspects. Params are stored as strings in the
 * eligibility_rules table; this enum is the type-safe view of them.
 */
public enum EligibilityParam {

    AGE_MIN("age"),
    AGE_MAX("age"),
    INCOME_MAX("annual family income"),
    GENDER("gender"),
    STATE("state"),
    OCCUPATION("occupation"),
    EDUCATION("education qualification"),
    EMPLOYMENT("employment status"),
    SOCIAL_CATEGORY("social category"),
    DISABILITY("disability status");

    public final String label;

    EligibilityParam(String label) { this.label = label; }

    public static Optional<EligibilityParam> from(String raw) {
        try {
            return Optional.of(valueOf(raw.trim().toUpperCase()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
