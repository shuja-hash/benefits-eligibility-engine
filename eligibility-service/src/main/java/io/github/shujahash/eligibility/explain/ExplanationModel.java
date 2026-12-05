package io.github.shujahash.eligibility.explain;

/** A language model that turns a prompt into text. Kept as an interface so the provider can be swapped. */
public interface ExplanationModel {

    String name();

    String complete(String systemPrompt, String userPrompt);
}
