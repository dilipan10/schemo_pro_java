package com.schemo.dto;

import com.schemo.entity.EligibilityRule;
import com.schemo.entity.Scheme;

import java.time.LocalDate;
import java.util.List;

/** Read model for schemes, including their declarative eligibility rules. */
public record SchemeResponse(
        Long id,
        String code,
        String name,
        String description,
        String department,
        String category,
        String schemeType,
        String benefits,
        String requiredDocuments,
        String applicationProcedure,
        String officialUrl,
        String infoSource,
        LocalDate lastVerifiedDate,
        boolean verified,
        boolean active,
        List<RuleResponse> rules
) {
    public record RuleResponse(String param, String operator, String value, String description) {
        static RuleResponse from(EligibilityRule r) {
            return new RuleResponse(r.getParam(), r.getOperator(), r.getValue(), r.getDescription());
        }
    }

    public static SchemeResponse from(Scheme s, boolean includeRules) {
        return new SchemeResponse(
                s.getId(), s.getCode(), s.getName(), s.getDescription(), s.getDepartment(),
                s.getCategory(), s.getSchemeType(), s.getBenefits(), s.getRequiredDocuments(),
                s.getApplicationProcedure(), s.getOfficialUrl(), s.getInfoSource(),
                s.getLastVerifiedDate(), Boolean.TRUE.equals(s.getVerified()), Boolean.TRUE.equals(s.getActive()),
                includeRules ? s.getEligibilityRules().stream().map(RuleResponse::from).toList() : List.of());
    }
}
