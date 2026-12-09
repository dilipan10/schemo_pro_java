package com.schemo.util;

/** Friendly labels for the three eligibility statuses. */
public final class StatusLabels {

    private StatusLabels() { }

    public static String label(String status) {
        return switch (status) {
            case "ELIGIBLE" -> "ELIGIBLE";
            case "NOT_ELIGIBLE" -> "NOT ELIGIBLE";
            case "NEEDS_MORE_INFORMATION" -> "NEEDS INFO";
            default -> status;
        };
    }

    /** Bootstrap-friendly color class per status. */
    public static String colorClass(String status) {
        return switch (status) {
            case "ELIGIBLE" -> "badge-eligible";
            case "NOT_ELIGIBLE" -> "badge-danger";
            case "NEEDS_MORE_INFORMATION" -> "badge-warn";
            default -> "";
        };
    }
}
