package com.schemo.dto;

/**
 * Quick eligibility check payload. If profile facts are supplied they are
 * used as-is (ad-hoc check); otherwise the saved profile of the
 * authenticated user is loaded.
 */
public record EligibilityCheckRequest(
        Long schemeId,          // optional: check only this scheme
        Integer age,
        Long annualFamilyIncome,
        String gender,
        String state,
        String occupation,
        String educationQualification,
        String employmentStatus,
        String socialCategory,
        Boolean hasDisability
) {
    public boolean hasAnyFact() {
        return age != null || annualFamilyIncome != null || notBlank(gender) || notBlank(state)
                || notBlank(occupation) || notBlank(educationQualification)
                || notBlank(employmentStatus) || notBlank(socialCategory) || hasDisability != null;
    }

    private static boolean notBlank(String s) { return s != null && !s.isBlank(); }
}
