package com.schemo.eligibility;

import com.schemo.entity.EligibilityRule;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;

/**
 * Compares one profile fact against one stored rule using the rule's operator.
 * Pure, stateless logic — trivially unit-testable.
 *
 * Operators:
 *   EQ / NEQ  — case-insensitive string compare (also booleans)
 *   IN / NOT_IN — pipe-separated candidate list
 *   GTE / LTE — numeric compare (age, income, and any numeric fact)
 *   BETWEEN   — "lo|hi" numeric range
 */
@Component
public class RuleEvaluator {

    /**
     * @param rule      the stored condition
     * @param fact      the user's value (must be non-empty; caller skips otherwise)
     * @return true when the condition is satisfied
     */
    public boolean satisfies(EligibilityRule rule, String fact) {
        String op = rule.getOperator().trim().toUpperCase(Locale.ROOT);
        String expected = rule.getValue() == null ? "" : rule.getValue().trim();

        return switch (op) {
            case "EQ" -> norm(fact).equals(norm(expected));
            case "NEQ" -> !norm(fact).equals(norm(expected));
            case "IN" -> inList(norm(expected), norm(fact));
            case "NOT_IN" -> !inList(norm(expected), norm(fact));
            case "GTE" -> numeric(fact) >= numeric(expected);
            case "LTE" -> numeric(fact) <= numeric(expected);
            case "BETWEEN" -> between(expected, fact);
            default -> false; // unknown operators fail closed for safety
        };
    }

    private static String norm(String s) { return s == null ? "" : s.trim().toLowerCase(Locale.ROOT); }

    private static boolean inList(String candidates, String fact) {
        for (String c : candidates.split("\\|")) {
            if (c.trim().toLowerCase(Locale.ROOT).equals(fact)) return true;
        }
        return false;
    }

    private static double numeric(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return Double.NEGATIVE_INFINITY;
        }
    }

    private static boolean between(String range, String fact) {
        String[] parts = range.split("\\|");
        if (parts.length != 2) return false;
        double v = numeric(fact);
        return v >= numeric(parts[0]) && v <= numeric(parts[1]);
    }

    /** Parses a stored rule param, tolerating unknown values (treated as unevaluable). */
    public Optional<EligibilityParam> parseParam(EligibilityRule rule) {
        return EligibilityParam.from(rule.getParam());
    }
}
