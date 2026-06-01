package org.firstprfoundation.web.dto;

import org.firstprfoundation.domain.Faq;

import java.time.Instant;
import java.util.UUID;

public record FaqResponse(
        UUID id, String question, String answerMd, String category, int sortOrder, Instant updatedAt) {

    public static FaqResponse from(Faq faq) {
        return new FaqResponse(
                faq.getId(),
                faq.getQuestion(),
                faq.getAnswerMd(),
                faq.getCategory(),
                faq.getSortOrder(),
                faq.getUpdatedAt());
    }
}
