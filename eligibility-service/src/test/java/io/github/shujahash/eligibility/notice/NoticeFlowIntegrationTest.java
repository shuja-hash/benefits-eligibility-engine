package io.github.shujahash.eligibility.notice;

import com.jayway.jsonpath.JsonPath;
import io.github.shujahash.eligibility.TestcontainersConfiguration;
import io.github.shujahash.eligibility.events.DeterminationEvent;
import io.github.shujahash.eligibility.rules.Outcome;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class NoticeFlowIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    NoticeService noticeService;

    @Autowired
    NoticeRepository noticeRepository;

    @Test
    void pendingDeterminationProducesNoticeThroughKafka() throws Exception {
        // No activity reported -> PENDING_VERIFICATION
        String content = mvc.perform(post("/api/determinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"age\": 30, \"inExpansionGroup\": true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.outcome").value("PENDING_VERIFICATION"))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(content, "$.id");

        // API -> outbox -> Kafka -> listener -> notice table (asynchronous)
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                mvc.perform(get("/api/determinations/{id}/notice", id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.noticeType").value("VERIFICATION_REQUEST")));
    }

    @Test
    void sameEventTwiceCreatesOneNotice() {
        Instant occurredAt = Instant.parse("2027-01-15T10:00:00Z");
        DeterminationEvent event = new DeterminationEvent(
                UUID.randomUUID(), Outcome.PENDING_VERIFICATION, "test", occurredAt);

        noticeService.handle(event);
        noticeService.handle(event);

        assertThat(noticeRepository.countByDeterminationId(event.determinationId())).isEqualTo(1);
        assertThat(noticeRepository.findByDeterminationId(event.determinationId()))
                .get()
                .extracting(Notice::getRespondBy)
                .isEqualTo(LocalDate.of(2027, 2, 14));
    }

    @Test
    void compliantEventCreatesNoNotice() {
        DeterminationEvent event = new DeterminationEvent(
                UUID.randomUUID(), Outcome.COMPLIANT, "test", Instant.now());

        noticeService.handle(event);

        assertThat(noticeRepository.findByDeterminationId(event.determinationId())).isEmpty();
    }
}
