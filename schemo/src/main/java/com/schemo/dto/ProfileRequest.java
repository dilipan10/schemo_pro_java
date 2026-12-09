package com.schemo.dto;

import jakarta.validation.constraints.*;

/**
 * Onboarding form payload. All fields except fullName and age are optional:
 * the eligibility engine returns NEEDS_MORE_INFORMATION when a scheme
 * needs a field the user has not provided.
 */
public record ProfileRequest(

        @NotBlank @Size(min = 3, max = 100)
        String fullName,

        @NotNull @Min(0) @Max(120)
        Integer age,

        @Pattern(regexp = "MALE|FEMALE|OTHER|", flags = Pattern.Flag.CASE_INSENSITIVE)
        String gender,

        @Size(max = 60)
        String state,

        @Size(max = 60)
        String district,

        @Min(0)
        Long annualFamilyIncome,

        @Size(max = 80)
        String occupation,

        @Size(max = 100)
        String educationQualification,

        @Size(max = 60)
        String employmentStatus,

        @Pattern(regexp = "GEN|OBC|SC|ST|", flags = Pattern.Flag.CASE_INSENSITIVE)
        String socialCategory,

        Boolean hasDisability,

        @Size(max = 200)
        String disabilityDetails
) {

    /** Completion %: 2 mandatory fields + 10 optional, weighted evenly. */
    public int completionPercent() {
        int filled = 2; // fullName + age
        if (gender != null && !gender.isBlank()) filled++;
        if (state != null && !state.isBlank()) filled++;
        if (district != null && !district.isBlank()) filled++;
        if (annualFamilyIncome != null) filled++;
        if (occupation != null && !occupation.isBlank()) filled++;
        if (educationQualification != null && !educationQualification.isBlank()) filled++;
        if (employmentStatus != null && !employmentStatus.isBlank()) filled++;
        if (socialCategory != null && !socialCategory.isBlank()) filled++;
        if (hasDisability != null) filled++;
        return Math.min(100, filled * 10);
    }
}
