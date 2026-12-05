package io.github.shujahash.eligibility.explain;

import com.jayway.jsonpath.JsonPath;
import io.github.shujahash.eligibility.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Points the explainer at a port where nothing listens, so the template fallback must kick in. */
@SpringBootTest(properties = "explainer.ollama.base-url=http://localhost:1")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ExplanationFallbackIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void fallsBackToTemplateWhenModelIsDown() throws Exception {
        String content = mvc.perform(post("/api/determinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"age\": 40, \"inExpansionGroup\": true, \"exemptions\": [\"MEDICALLY_FRAIL\"]}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(content, "$.id");

        mvc.perform(get("/api/determinations/{id}/explanation", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("TEMPLATE"))
                .andExpect(jsonPath("$.explanation").value(org.hamcrest.Matchers.containsString("MEDICALLY_FRAIL")));
    }

    @Test
    void unknownDeterminationReturns404() throws Exception {
        mvc.perform(get("/api/determinations/{id}/explanation", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
