package io.github.shujahash.eligibility.explain;

import io.github.shujahash.eligibility.notice.NoticeResponse;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cheap faithfulness check on model output: every dollar amount and every year it mentions
 * must come from the facts we gave it. If not, we throw the answer away and use the template.
 */
final class OutputGuard {

    private static final Pattern DOLLARS = Pattern.compile("\\$\\s?([0-9][0-9,]*(?:\\.[0-9]{2})?)");
    private static final Pattern YEAR = Pattern.compile("\\b(20[0-9]{2})\\b");
    private static final Set<String> ALLOWED_AMOUNTS = Set.of("580", "580.00");
    /** Phrases the model has produced before that misstate the rules. */
    private static final Set<String> BANNED_PHRASES = Set.of(
            "next 30 days", "be processed", "being processed");

    private OutputGuard() {
    }

    static boolean isFaithful(String text, NoticeResponse notice) {
        Matcher dollars = DOLLARS.matcher(text);
        while (dollars.find()) {
            if (!ALLOWED_AMOUNTS.contains(dollars.group(1).replace(",", ""))) {
                return false;
            }
        }
        Matcher year = YEAR.matcher(text);
        while (year.find()) {
            if (notice == null || !year.group(1).equals(String.valueOf(notice.respondBy().getYear()))) {
                return false;
            }
        }
        String lower = text.toLowerCase();
        return BANNED_PHRASES.stream().noneMatch(lower::contains);
    }
}
