package io.github.shujahash.eligibility.api;

import io.github.shujahash.eligibility.TestcontainersConfiguration;
import io.github.shujahash.eligibility.persistence.DeterminationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class DeterminationApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    DeterminationRepository repository;

    @Test
    void compliantApplicantIsSavedAndCanBeFetched() throws Exception {
        String body = """
                {
                  "age": 30,
                  "inExpansionGroup": true,
                  "activity": {
                    "workHours": 50,
                    "communityServiceHours": 30,
                    "workProgramHours": 0,
                    "halfTimeStudent": false,
                    "monthlyIncome": 0
                  }
                }
                """;

        long before = repository.count();

        String location = mvc.perform(post("/api/determinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.outcome").value("COMPLIANT"))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andReturn().getResponse().getHeader("Location");

        assertThat(repository.count()).isEqualTo(before + 1);

        mvc.perform(get(URI.create(location)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value("COMPLIANT"));
    }

    @Test
    void exemptApplicantReturnsReason() throws Exception {
        String body = """
                {"age": 45, "inExpansionGroup": true, "exemptions": ["MEDICALLY_FRAIL"]}
                """;

        mvc.perform(post("/api/determinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("EXEMPT"))
                .andExpect(jsonPath("$.reason").value("Mandatory exemption: MEDICALLY_FRAIL"));
    }

    @Test
    void invalidAgeIsRejected() throws Exception {
        mvc.perform(post("/api/determinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"age\": -1, \"inExpansionGroup\": true}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void negativeHoursAreRejected() throws Exception {
        mvc.perform(post("/api/determinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"age\": 30, \"inExpansionGroup\": true, \"activity\": {\"workHours\": -5}}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownIdReturns404() throws Exception {
        mvc.perform(get("/api/determinations/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
