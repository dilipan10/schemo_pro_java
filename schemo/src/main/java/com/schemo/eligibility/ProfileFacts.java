package com.schemo.eligibility;

import com.schemo.entity.UserProfile;

import java.util.Optional;

/**
 * Read-only view of the profile data relevant to eligibility.
 * Wraps UserProfile so the engine depends on an abstraction, not the entity,
 * and so quick checks can run without a saved profile (from request data).
 */
public record ProfileFacts(
        Integer age,
        Long annualFamilyIncome,
        String gender,
        String state,
        String occupation,
        String education,
        String employment,
        String socialCategory,
        Boolean hasDisability
) {

    public static ProfileFacts from(UserProfile p) {
        return new ProfileFacts(
                p.getAge() != null && p.getAge() > 0 ? p.getAge() : null,
                p.getAnnualFamilyIncome(),
                p.getGender(),
                p.getState(),
                p.getOccupation(),
                p.getEducationQualification(),
                p.getEmploymentStatus(),
                p.getSocialCategory(),
                p.getHasDisability());
    }

    /** Value the given parameter inspects, empty when the user has not provided it. */
    public Optional<String> factFor(EligibilityParam param) {
        String v = switch (param) {
            case AGE_MIN, AGE_MAX -> age == null ? null : String.valueOf(age);
            case INCOME_MAX -> annualFamilyIncome == null ? null : String.valueOf(annualFamilyIncome);
            case GENDER -> gender;
            case STATE -> state;
            case OCCUPATION -> occupation;
            case EDUCATION -> education;
            case EMPLOYMENT -> employment;
            case SOCIAL_CATEGORY -> socialCategory;
            case DISABILITY -> hasDisability == null ? null : String.valueOf(hasDisability);
        };
        return Optional.ofNullable(v == null || v.isBlank() ? null : v);
    }
}
