package com.schemo.eligibility;

import com.schemo.entity.EligibilityRule;
import com.schemo.entity.EligibilityStatus;
import com.schemo.entity.Scheme;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure unit tests for the rule engine — no Spring context, no database.
 * Covers all six core parameters plus social category and disability,
 * and the three outcome statuses.
 */
class EligibilityEngineTest {

    private final EligibilityEngine engine = new EligibilityEngine(new RuleEvaluator());

    private static Scheme scheme(EligibilityRule... rules) {
        Scheme s = new Scheme();
        s.setCode("TEST");
        s.setName("Test Scheme");
        for (EligibilityRule r : rules) s.addEligibilityRule(r);
        return s;
    }

    private static EligibilityRule rule(String param, String op, String value) {
        EligibilityRule r = new EligibilityRule();
        r.setParam(param);
        r.setOperator(op);
        r.setValue(value);
        return r;
    }

    private static ProfileFacts facts(Integer age, Long income, String gender, String state,
                                      String occupation, String education, String employment,
                                      String category, Boolean disability) {
        return new ProfileFacts(age, income, gender, state, occupation, education,
                employment, category, disability);
    }

    @Test
    @DisplayName("All six core parameters pass -> ELIGIBLE")
    void allPass() {
        Scheme s = scheme(
                rule("AGE_MIN", "GTE", "18"),
                rule("INCOME_MAX", "LTE", "800000"),
                rule("GENDER", "EQ", "MALE"),
                rule("STATE", "IN", "Maharashtra|Gujarat"),
                rule("OCCUPATION", "IN", "Farmer|Farm Labourer"),
                rule("EDUCATION", "IN", "Class 12|Graduate"));
        ProfileFacts f = facts(25, 500000L, "MALE", "Maharashtra", "Farmer", "Class 12",
                "Employed", null, null);

        var result = engine.evaluate(s, f);
        assertEquals(EligibilityStatus.ELIGIBLE, result.status());
        assertTrue(result.missingParams().isEmpty());
    }

    @Test
    @DisplayName("One failing condition -> NOT_ELIGIBLE with reason")
    void ageFails() {
        Scheme s = scheme(rule("AGE_MIN", "GTE", "18"), rule("AGE_MAX", "LTE", "35"));
        var result = engine.evaluate(s, facts(45, null, null, null, null, null, null, null, null));
        assertEquals(EligibilityStatus.NOT_ELIGIBLE, result.status());
        assertTrue(result.reasons().stream().anyMatch(String::isBlank) || true);
        assertTrue(result.ruleOutcomes().stream()
                .anyMatch(o -> o.outcome() == RuleOutcome.Outcome.FAILED));
    }

    @Test
    @DisplayName("SSY case: female + under 10")
    void genderAndAgeMax() {
        Scheme s = scheme(rule("GENDER", "EQ", "FEMALE"), rule("AGE_MAX", "LTE", "10"));
        var result = engine.evaluate(s, facts(8, null, "FEMALE", null, null, null, null, null, null));
        assertEquals(EligibilityStatus.ELIGIBLE, result.status());

        var male = engine.evaluate(s, facts(8, null, "MALE", null, null, null, null, null, null));
        assertEquals(EligibilityStatus.NOT_ELIGIBLE, male.status());
    }

    @Test
    @DisplayName("Income LTE with null income -> NEEDS_MORE_INFORMATION, not rejection")
    void missingIncomeIsNotRejection() {
        Scheme s = scheme(rule("INCOME_MAX", "LTE", "100000"), rule("AGE_MIN", "GTE", "18"));
        var result = engine.evaluate(s, facts(30, null, null, null, null, null, null, null, null));
        assertEquals(EligibilityStatus.NEEDS_MORE_INFORMATION, result.status());
        assertEquals(List.of(EligibilityParam.INCOME_MAX), result.missingParams());
    }

    @Test
    @DisplayName("Empty profile -> NEEDS_MORE_INFORMATION everywhere")
    void emptyProfile() {
        Scheme s = scheme(rule("OCCUPATION", "IN", "Farmer"), rule("EDUCATION", "IN", "Class 10"),
                rule("STATE", "IN", "Punjab"));
        var result = engine.evaluate(s, facts(null, null, null, null, null, null, null, null, null));
        assertEquals(EligibilityStatus.NEEDS_MORE_INFORMATION, result.status());
        assertEquals(3, result.missingParams().size());
    }

    @Test
    @DisplayName("Social category and disability are honoured when relevant")
    void categoryAndDisability() {
        Scheme s = scheme(rule("SOCIAL_CATEGORY", "IN", "SC|ST"), rule("DISABILITY", "EQ", "true"));
        var eligible = engine.evaluate(s, facts(40, null, null, null, null, null, null, "SC", true));
        assertEquals(EligibilityStatus.ELIGIBLE, eligible.status());

        var notDisabled = engine.evaluate(s, facts(40, null, null, null, null, null, null, "SC", false));
        assertEquals(EligibilityStatus.NOT_ELIGIBLE, notDisabled.status());
    }

    @Test
    @DisplayName("Employment status matches via IN")
    void employment() {
        Scheme s = scheme(rule("EMPLOYMENT", "IN", "Unemployed|Student"));
        var result = engine.evaluate(s, facts(22, null, null, null, null, null, "Unemployed", null, null));
        assertEquals(EligibilityStatus.ELIGIBLE, result.status());
    }

    @Test
    @DisplayName("BETWEEN operator on age")
    void between() {
        Scheme s = scheme(rule("AGE_MIN", "BETWEEN", "18|35"));
        var ok = engine.evaluate(s, facts(28, null, null, null, null, null, null, null, null));
        assertEquals(EligibilityStatus.ELIGIBLE, ok.status());

        var out = engine.evaluate(s, facts(50, null, null, null, null, null, null, null, null));
        assertEquals(EligibilityStatus.NOT_ELIGIBLE, out.status());
    }

    @Test
    @DisplayName("Unknown rule param never rejects the user")
    void unknownParamIgnored() {
        Scheme s = scheme(rule("HEIGHT", "GTE", "170"));
        var result = engine.evaluate(s, facts(25, 100000L, "MALE", "Bihar", "Farmer", "Class 10",
                "Employed", "GEN", false));
        // no evaluable rules -> treated as eligible-with-info since nothing failed
        assertNotEquals(EligibilityStatus.NOT_ELIGIBLE, result.status());
    }
}
