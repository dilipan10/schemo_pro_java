package com.schemo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/** Admin payload for creating/updating a scheme and its eligibility rules. */
public record SchemeRequest(

        @NotBlank @Size(max = 40) @Pattern(regexp = "[A-Z0-9-]+")
        String code,

        @NotBlank @Size(max = 200)
        String name,

        @NotBlank
        String description,

        @Size(max = 150)
        String department,

        @NotBlank @Pattern(regexp = "EDUCATION|AGRICULTURE|EMPLOYMENT|HEALTHCARE|WOMEN_WELFARE|FINANCIAL|HOUSING|SOCIAL_WELFARE")
        String category,

        @NotBlank @Pattern(regexp = "CENTRAL|STATE")
        String schemeType,

        String benefits,
        String requiredDocuments,
        String applicationProcedure,

        @Size(max = 500)
        String officialUrl,

        @Size(max = 300)
        String infoSource,

        LocalDate lastVerifiedDate,
        Boolean verified,
        Boolean active,

        List<RuleRequest> rules
) {
    public record RuleRequest(
            @NotBlank String param,
            @NotBlank String operator,
            @NotBlank String value,
            String description
    ) {
        public static final java.util.Set<String> PARAMS = java.util.Set.of(
                "AGE_MIN", "AGE_MAX", "INCOME_MAX", "GENDER", "STATE", "OCCUPATION",
                "EDUCATION", "EMPLOYMENT", "SOCIAL_CATEGORY", "DISABILITY");
        public static final java.util.Set<String> OPERATORS = java.util.Set.of(
                "EQ", "NEQ", "IN", "NOT_IN", "GTE", "LTE", "BETWEEN");
    }
}
