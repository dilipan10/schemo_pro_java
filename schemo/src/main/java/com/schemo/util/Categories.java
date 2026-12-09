package com.schemo.util;

import java.util.List;

/** Scheme category constants shared by admin UI, filters and seeds. */
public final class Categories {

    public static final List<String> ALL = List.of(
            "EDUCATION", "AGRICULTURE", "EMPLOYMENT", "HEALTHCARE",
            "WOMEN_WELFARE", "FINANCIAL", "HOUSING", "SOCIAL_WELFARE");

    private Categories() { }

    public static String label(String code) {
        return switch (code) {
            case "EDUCATION" -> "Education";
            case "AGRICULTURE" -> "Agriculture";
            case "EMPLOYMENT" -> "Employment";
            case "HEALTHCARE" -> "Healthcare";
            case "WOMEN_WELFARE" -> "Women and Child Welfare";
            case "FINANCIAL" -> "Financial Assistance";
            case "HOUSING" -> "Housing";
            case "SOCIAL_WELFARE" -> "Social Welfare";
            default -> code;
        };
    }
}
