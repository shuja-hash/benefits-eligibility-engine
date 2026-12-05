package io.github.shujahash.eligibility.notice;

import java.time.LocalDate;
import java.util.UUID;

public record NoticeResponse(UUID id, UUID determinationId, String noticeType, LocalDate respondBy) {

    static NoticeResponse from(Notice n) {
        return new NoticeResponse(n.getId(), n.getDeterminationId(), n.getNoticeType(), n.getRespondBy());
    }
}
