package com.schemo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.Instant;

/**
 * Demographic and socio-economic data collected during onboarding.
 * Nullable fields are intentional: the eligibility engine treats
 * missing values as NEEDS_MORE_INFORMATION, never as failure.
 */
@Entity
@Table(name = "user_profiles", indexes = {
        @Index(name = "idx_profile_user", columnList = "user_id", unique = true),
        @Index(name = "idx_profile_state", columnList = "state")
})
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @NotBlank
    @Size(max = 100)
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Min(0) @Max(120)
    @Column(nullable = false)
    private Integer age;

    @Pattern(regexp = "MALE|FEMALE|OTHER", flags = Pattern.Flag.CASE_INSENSITIVE)
    @Column(length = 10)
    private String gender;

    @Size(max = 60)
    @Column(length = 60)
    private String state;

    @Size(max = 60)
    @Column(length = 60)
    private String district;

    /** Annual family income in INR. */
    @Min(0)
    @Column(name = "annual_family_income")
    private Long annualFamilyIncome;

    @Size(max = 80)
    @Column(length = 80)
    private String occupation;

    @Size(max = 100)
    @Column(name = "education_qualification", length = 100)
    private String educationQualification;

    @Size(max = 60)
    @Column(name = "employment_status", length = 60)
    private String employmentStatus;

    /** GEN / OBC / SC / ST — only when user chooses to provide it. */
    @Size(max = 10)
    @Column(name = "social_category", length = 10)
    private String socialCategory;

    @Column(name = "has_disability")
    private Boolean hasDisability;

    @Column(name = "disability_details", length = 200)
    private String disabilityDetails;

    /** 0–100, computed server-side for the dashboard indicator. */
    @Min(0) @Max(100)
    @Column(nullable = false)
    private Integer profileCompletion = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() { createdAt = updatedAt = Instant.now(); }

    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }

    public Long getId() { return id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public Long getAnnualFamilyIncome() { return annualFamilyIncome; }
    public void setAnnualFamilyIncome(Long income) { this.annualFamilyIncome = income; }

    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }

    public String getEducationQualification() { return educationQualification; }
    public void setEducationQualification(String q) { this.educationQualification = q; }

    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String s) { this.employmentStatus = s; }

    public String getSocialCategory() { return socialCategory; }
    public void setSocialCategory(String c) { this.socialCategory = c; }

    public Boolean getHasDisability() { return hasDisability; }
    public void setHasDisability(Boolean b) { this.hasDisability = b; }

    public String getDisabilityDetails() { return disabilityDetails; }
    public void setDisabilityDetails(String d) { this.disabilityDetails = d; }

    public Integer getProfileCompletion() { return profileCompletion; }
    public void setProfileCompletion(Integer p) { this.profileCompletion = p; }
}
