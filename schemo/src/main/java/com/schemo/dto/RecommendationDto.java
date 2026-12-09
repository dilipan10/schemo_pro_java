package com.schemo.dto;

import com.schemo.entity.Recommendation;

import java.time.Instant;

/** Recommendation card model used by the API and the Thymeleaf page. */
public record RecommendationDto(
        Long id,
        Long schemeId,
        String schemeName,
        String schemeCode,
        String category,
        String schemeType,
        String department,
        String shortDescription,
        String benefits,
        String officialUrl,
        String status,
        String reasonsJson,
        Instant createdAt,
        boolean saved
) {
    public static RecommendationDto from(Recommendation r, boolean saved) {
        return new RecommendationDto(
                r.getId(), r.getScheme().getId(), r.getScheme().getName(), r.getScheme().getCode(),
                r.getScheme().getCategory(), r.getScheme().getSchemeType(), r.getScheme().getDepartment(),
                shorten(r.getScheme().getDescription(), 220),
                r.getScheme().getBenefits(),
                r.getScheme().getOfficialUrl(),
                r.getStatus().name(),
                r.getReasons(),
                r.getCreatedAt(),
                saved);
    }

    private static String shorten(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
