package io.github.shujahash.eligibility.config;

import io.github.shujahash.eligibility.rules.EligibilityEngine;
import io.github.shujahash.eligibility.rules.StatePolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RulesConfig {

    @Bean
    public EligibilityEngine eligibilityEngine() {
        return new EligibilityEngine();
    }

    @Bean
    public StatePolicy statePolicy() {
        return StatePolicy.defaults();
    }
}
