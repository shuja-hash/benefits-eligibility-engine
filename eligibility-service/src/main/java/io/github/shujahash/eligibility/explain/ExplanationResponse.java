package io.github.shujahash.eligibility.explain;

/** source is "AI" when the model answered, "TEMPLATE" when we fell back. */
public record ExplanationResponse(String explanation, String source, String model) {
}
