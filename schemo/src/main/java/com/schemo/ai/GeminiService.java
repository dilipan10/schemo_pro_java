package com.schemo.ai;

import com.schemo.entity.EligibilityRule;
import com.schemo.entity.Scheme;
import com.schemo.repository.SchemeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * The ONLY class allowed to talk to the AI (Module 9).
 *
 * Rules of engagement:
 *   - Explains schemes, documents, procedures — yes.
 *   - Decides eligibility — NEVER. That belongs to the Java rule engine,
 *     and every prompt states this explicitly.
 *   - Scope: prompts are built from the scheme data in the database at
 *     question time, so answers always reflect the latest catalogue.
 *   - Fallback: any failure yields a helpful message, never a crash.
 */
@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private static final String SYSTEM_INSTRUCTION = """
            You are the Schemo assistant. You help Indian citizens understand government
            welfare schemes in simple, clear English (Hindi words where they help).

            STRICT RULES:
            1. You NEVER decide or predict whether a user is eligible for a scheme.
               Eligibility is decided exclusively by Schemo's rule engine, whose result
               is provided to you. If asked "am I eligible?", explain the recorded
               conditions and direct the user to the eligibility check.
            2. Base answers on the SCHEME DATA provided in the question context.
               If the data does not contain the answer, say so honestly and point to
               the official portal URL from the data.
            3. Never invent scheme details, amounts, dates or links.
            4. Keep answers short (under 200 words), friendly and jargon-free.
            """;

    private static final String FALLBACK_MESSAGE = """
            I could not reach the AI service right now. Here is what I can tell you without it:

            • The eligibility results shown on your dashboard are produced by Schemo's
              rule engine and are unaffected by this outage.
            • Please retry your question in a little while, or open the scheme's
              details page for benefits, documents and the official application link.
            """;

    private final GeminiClient geminiClient;
    private final SchemeRepository schemeRepository;

    public GeminiService(GeminiClient geminiClient, SchemeRepository schemeRepository) {
        this.geminiClient = geminiClient;
        this.schemeRepository = schemeRepository;
    }

    /**
     * @param question   user's question
     * @param schemeCode optional scheme to scope the answer to
     * @param engineVerdict optional rule-engine status for that scheme (context only)
     */
    public String ask(String question, String schemeCode, String engineVerdict) {
        String context = buildContext(schemeCode, engineVerdict);
        try {
            String answer = geminiClient.generate(SYSTEM_INSTRUCTION, context + "\n\nUser question: " + question);
            return answer == null || answer.isBlank() ? FALLBACK_MESSAGE : answer;
        } catch (GeminiClient.GeminiUnavailableException e) {
            log.info("Serving fallback answer: {}", e.getMessage());
            return FALLBACK_MESSAGE;
        }
    }

    public boolean isConfigured() {
        return geminiClient.isConfigured();
    }

    /** Assembles the scheme facts the model may reference. */
    private String buildContext(String schemeCode, String engineVerdict) {
        StringBuilder ctx = new StringBuilder("SCHEMO CONTEXT\n");
        if (schemeCode != null && !schemeCode.isBlank()) {
            Optional<Scheme> scheme = schemeRepository.findByCode(schemeCode);
            if (scheme.isPresent()) {
                Scheme s = scheme.get();
                ctx.append("Scheme: ").append(s.getName())
                        .append(" (").append(s.getCode()).append(")\n")
                        .append("Department: ").append(nullSafe(s.getDepartment())).append('\n')
                        .append("Description: ").append(nullSafe(s.getDescription())).append('\n')
                        .append("Benefits: ").append(nullSafe(s.getBenefits())).append('\n')
                        .append("Required documents: ").append(nullSafe(s.getRequiredDocuments())).append('\n')
                        .append("Application procedure: ").append(nullSafe(s.getApplicationProcedure())).append('\n')
                        .append("Official URL: ").append(nullSafe(s.getOfficialUrl())).append('\n')
                        .append("Verified: ").append(Boolean.TRUE.equals(s.getVerified())).append('\n');
                if (!s.getEligibilityRules().isEmpty()) {
                    ctx.append("Recorded eligibility conditions:\n");
                    for (EligibilityRule r : s.getEligibilityRules()) {
                        ctx.append("  - ").append(r.getParam()).append(' ').append(r.getOperator())
                                .append(' ').append(r.getValue());
                        if (r.getDescription() != null && !r.getDescription().isBlank()) {
                            ctx.append(" (").append(r.getDescription()).append(')');
                        }
                        ctx.append('\n');
                    }
                }
            } else {
                ctx.append("No scheme with code ").append(schemeCode).append(" exists.\n");
            }
        } else {
            long count = schemeRepository.countByActiveTrue();
            ctx.append("Active schemes in catalogue: ").append(count).append('\n');
        }
        if (engineVerdict != null) {
            ctx.append("RULE ENGINE VERDICT (already decided, do not re-decide): ")
                    .append(engineVerdict).append('\n');
        }
        return ctx.toString();
    }

    private String nullSafe(String s) { return s == null || s.isBlank() ? "not recorded" : s; }
}
