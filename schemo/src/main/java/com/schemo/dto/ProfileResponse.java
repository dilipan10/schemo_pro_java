package com.schemo.dto;

import com.schemo.entity.UserProfile;

/** Read model returned by GET/PUT /api/users/profile. */
public record ProfileResponse(
        Long userId,
        String fullName,
        Integer age,
        String gender,
        String state,
        String district,
        Long annualFamilyIncome,
        String occupation,
        String educationQualification,
        String employmentStatus,
        String socialCategory,
        Boolean hasDisability,
        String disabilityDetails,
        Integer profileCompletion
) {
    public static ProfileResponse from(UserProfile p) {
        return new ProfileResponse(
                p.getUser().getId(), p.getFullName(), p.getAge(), p.getGender(),
                p.getState(), p.getDistrict(), p.getAnnualFamilyIncome(), p.getOccupation(),
                p.getEducationQualification(), p.getEmploymentStatus(), p.getSocialCategory(),
                p.getHasDisability(), p.getDisabilityDetails(), p.getProfileCompletion());
    }
}
