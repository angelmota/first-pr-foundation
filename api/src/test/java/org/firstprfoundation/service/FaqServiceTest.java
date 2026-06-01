package org.firstprfoundation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.domain.FaqRepository;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.support.OutboxAssertions;
import org.firstprfoundation.support.TestSeedIds;
import org.firstprfoundation.web.dto.CreateFaqRequest;
import org.firstprfoundation.web.dto.UpdateFaqRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FaqServiceTest {

    @Autowired
    private FaqService faqService;

    @Autowired
    private FaqRepository faqRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listPublic_ordersByCategoryAndSortOrder() {
        assertThat(faqService.listPublic())
                .extracting(faq -> faq.category())
                .containsSubsequence("Grants", "Grants", "Partnerships");
    }

    @Test
    void create_faq_emitsCreatedEvent() throws Exception {
        long before = outboxEventRepository.count();

        var created = faqService.create(
                new CreateFaqRequest(
                        "Can volunteers apply?",
                        "Volunteers should contact partners@fpr.demo.",
                        "Partnerships",
                        2));

        assertThat(created.category()).isEqualTo("Partnerships");
        assertThat(created.sortOrder()).isEqualTo(2);
        assertThat(outboxEventRepository.count()).isEqualTo(before + 1);
        OutboxAssertions.assertEnvelopeSchema(
                objectMapper,
                outboxEventRepository.findAll().getLast(),
                EventTypes.FAQ_CREATED,
                "faq");
    }

    @Test
    void update_faq_changesCategoryAndSortOrder() throws Exception {
        var updated = faqService.update(
                TestSeedIds.GENERAL_FAQ,
                new UpdateFaqRequest(
                        "Who can apply for a community grant?",
                        "Updated answer.",
                        "Funding",
                        5));

        assertThat(updated.category()).isEqualTo("Funding");
        assertThat(updated.sortOrder()).isEqualTo(5);
        OutboxAssertions.assertEnvelopeSchema(
                objectMapper,
                outboxEventRepository.findAll().getLast(),
                EventTypes.FAQ_UPDATED,
                "faq");
    }

    @Test
    void delete_faq_removesRowAndEmitsDeletedEvent() throws Exception {
        var created = faqService.create(
                new CreateFaqRequest("Temp question?", "Temp answer.", "General", 99));
        long before = outboxEventRepository.count();

        faqService.delete(created.id());

        assertThat(faqRepository.findById(created.id())).isEmpty();
        assertThat(outboxEventRepository.count()).isEqualTo(before + 1);
        OutboxAssertions.assertEnvelopeSchema(
                objectMapper,
                outboxEventRepository.findAll().getLast(),
                EventTypes.FAQ_DELETED,
                "faq");
    }
}
