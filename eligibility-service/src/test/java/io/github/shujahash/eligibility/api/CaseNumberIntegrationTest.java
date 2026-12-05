package io.github.shujahash.eligibility.api;

import com.jayway.jsonpath.JsonPath;
import io.github.shujahash.eligibility.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CaseNumberIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void eachDeterminationGetsAUniqueReadableCaseNumber() throws Exception {
        String first = create();
        String second = create();

        assertThat(first).isNotEqualTo(second);
    }

    private String create() throws Exception {
        String content = mvc.perform(post("/api/determinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"age\": 30, \"inExpansionGroup\": true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.caseNumber").value(matchesPattern("CASE-\\d{4}-\\d{6,}")))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(content, "$.caseNumber");
    }
}
