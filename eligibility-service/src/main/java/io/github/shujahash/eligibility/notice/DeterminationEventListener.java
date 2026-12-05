package io.github.shujahash.eligibility.notice;

import io.github.shujahash.eligibility.events.DeterminationEvent;
import io.github.shujahash.eligibility.events.Topics;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class DeterminationEventListener {

    private final JsonMapper jsonMapper;
    private final NoticeService noticeService;

    public DeterminationEventListener(JsonMapper jsonMapper, NoticeService noticeService) {
        this.jsonMapper = jsonMapper;
        this.noticeService = noticeService;
    }

    @KafkaListener(topics = Topics.DETERMINATIONS, groupId = "notice-service")
    public void onMessage(String payload) {
        DeterminationEvent event = jsonMapper.readValue(payload, DeterminationEvent.class);
        noticeService.handle(event);
    }
}
