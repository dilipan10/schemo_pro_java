package com.schemo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * A government welfare scheme. Eligibility conditions are stored as
 * {@link EligibilityRule} rows rather than code, so admins can adjust
 * criteria without recompiling.
 */
@Entity
@Table(name = "schemes", indexes = {
        @Index(name = "idx_scheme_code", columnList = "code", unique = true),
        @Index(name = "idx_scheme_category", columnList = "category"),
        @Index(name = "idx_scheme_type", columnList = "scheme_type")
})
public class Scheme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Short stable identifier, e.g. PM-KISAN. */
    @NotBlank
    @Size(max = 40)
    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @NotBlank
    @Size(max = 200)
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Size(max = 150)
    @Column(name = "department", length = 150)
    private String department;

    /** EDUCATION, AGRICULTURE, EMPLOYMENT, HEALTHCARE, WOMEN_WELFARE, FINANCIAL, HOUSING, SOCIAL_WELFARE. */
    @NotBlank
    @Size(max = 40)
    @Column(nullable = false, length = 40)
    private String category;

    /** CENTRAL or STATE. */
    @NotBlank
    @Size(max = 10)
    @Column(name = "scheme_type", nullable = false, length = 10)
    private String schemeType;

    @Column(columnDefinition = "TEXT")
    private String benefits;

    @Column(name = "required_documents", columnDefinition = "TEXT")
    private String requiredDocuments;

    @Column(name = "application_procedure", columnDefinition = "TEXT")
    private String applicationProcedure;

    @Size(max = 500)
    @Column(name = "official_url", length = 500)
    private String officialUrl;

    @Size(max = 300)
    @Column(name = "info_source", length = 300)
    private String infoSource;

    @Column(name = "last_verified_date")
    private LocalDate lastVerifiedDate;

    /** False until an admin verifies details against the official source. */
    @Column(name = "verified", nullable = false)
    private Boolean verified = false;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "scheme", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EligibilityRule> eligibilityRules = new ArrayList<>();

    @OneToMany(mappedBy = "scheme")
    private List<Recommendation> recommendations = new ArrayList<>();

    @OneToMany(mappedBy = "scheme")
    private List<SavedScheme> savedBy = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() { createdAt = updatedAt = Instant.now(); }

    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }

    public Long getId() { return id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSchemeType() { return schemeType; }
    public void setSchemeType(String schemeType) { this.schemeType = schemeType; }

    public String getBenefits() { return benefits; }
    public void setBenefits(String benefits) { this.benefits = benefits; }

    public String getRequiredDocuments() { return requiredDocuments; }
    public void setRequiredDocuments(String d) { this.requiredDocuments = d; }

    public String getApplicationProcedure() { return applicationProcedure; }
    public void setApplicationProcedure(String p) { this.applicationProcedure = p; }

    public String getOfficialUrl() { return officialUrl; }
    public void setOfficialUrl(String officialUrl) { this.officialUrl = officialUrl; }

    public String getInfoSource() { return infoSource; }
    public void setInfoSource(String infoSource) { this.infoSource = infoSource; }

    public LocalDate getLastVerifiedDate() { return lastVerifiedDate; }
    public void setLastVerifiedDate(LocalDate d) { this.lastVerifiedDate = d; }

    public Boolean getVerified() { return verified; }
    public void setVerified(Boolean verified) { this.verified = verified; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public List<EligibilityRule> getEligibilityRules() { return eligibilityRules; }
    public void addEligibilityRule(EligibilityRule rule) {
        eligibilityRules.add(rule);
        rule.setScheme(this);
    }
}
