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

import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class DeterminationListIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void newestDeterminationIsListedFirst() throws Exception {
        String content = mvc.perform(post("/api/determinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"age\": 70, \"inExpansionGroup\": true}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(content, "$.id");

        mvc.perform(get("/api/determinations").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].outcome").value("NOT_SUBJECT"))
                .andExpect(jsonPath("$.length()").value(lessThanOrEqualTo(5)));
    }
}
