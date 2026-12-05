package io.github.shujahash.eligibility.explain;

import io.github.shujahash.eligibility.api.DeterminationResponse;
import io.github.shujahash.eligibility.notice.NoticeResponse;

/**
 * Builds the prompt. Only engine output goes in (outcome + reason + notice date),
 * never free text typed by a user, which limits prompt-injection risk.
 * The next step is computed here, not by the model, so the model cannot invent one.
 */
public final class PromptBuilder {

    static final String SYSTEM_PROMPT = """
            You explain Medicaid work requirement decisions to applicants in plain language.
            Rules you must follow:
            - Use only the facts given. Do not invent rules, dates, amounts, deadlines, or programs.
            - Do not change, question, or soften the decision. The rules engine made it; you only explain it.
            - The requirement is checked per month. Never say the person must do something "for the next 30 days".
            - State the next step exactly as given in "Next step". Do not add conditions to it.
            - Write at about a 6th-grade reading level, in at most 4 short sentences.
            - No legal advice, no greetings, no markdown.
            """;

    static final String RULES_SUMMARY = """
            Background rules: adults aged 19 to 64 in the Medicaid expansion group must, each month, \
            do 80 hours of work, community service, or a work program (or a mix), or be in school at least \
            half time, or earn at least $580. Some people are exempt, for example parents or caretakers of a \
            child 13 or younger, people who are medically frail, and former foster youth under 26.""";

    private PromptBuilder() {
    }

    static String nextStep(DeterminationResponse d, NoticeResponse notice) {
        return switch (d.outcome()) {
            case PENDING_VERIFICATION -> notice != null
                    ? "Send proof that you met the requirement for the month being checked, by " + notice.respondBy() + "."
                    : "Watch for a notice. You will have 30 days to send proof that you met the requirement.";
            case NON_COMPLIANT -> "Contact your caseworker to ask about your options.";
            case NOT_SUBJECT, EXEMPT, COMPLIANT -> "Nothing is needed from you right now.";
        };
    }

    static String userPrompt(DeterminationResponse determination, NoticeResponse notice) {
        StringBuilder sb = new StringBuilder();
        sb.append("Decision: ").append(determination.outcome()).append('\n');
        sb.append("Reason from the rules engine: ").append(determination.reason()).append('\n');
        if (notice != null) {
            sb.append("Notice sent. Respond by: ").append(notice.respondBy()).append('\n');
        }
        sb.append("Next step: ").append(nextStep(determination, notice)).append('\n');
        sb.append('\n').append(RULES_SUMMARY).append('\n');
        sb.append("\nExplain this decision to the applicant.");
        return sb.toString();
    }
}
