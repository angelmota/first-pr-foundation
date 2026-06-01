package org.firstprfoundation.service;

import org.firstprfoundation.domain.Faq;
import org.firstprfoundation.domain.FaqRepository;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.exception.ResourceNotFoundException;
import org.firstprfoundation.support.AuthSupport;
import org.firstprfoundation.web.dto.CreateFaqRequest;
import org.firstprfoundation.web.dto.FaqResponse;
import org.firstprfoundation.web.dto.UpdateFaqRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FaqService {

    private final FaqRepository faqRepository;
    private final OutboxService outboxService;

    public FaqService(FaqRepository faqRepository, OutboxService outboxService) {
        this.faqRepository = faqRepository;
        this.outboxService = outboxService;
    }

    @Transactional(readOnly = true)
    public List<FaqResponse> listPublic() {
        return faqRepository.findAllByOrderByCategoryAscSortOrderAsc().stream()
                .map(FaqResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FaqResponse> listAllForAdmin() {
        return faqRepository.findAllByOrderByCategoryAscSortOrderAsc().stream()
                .map(FaqResponse::from)
                .toList();
    }

    @Transactional
    public FaqResponse create(CreateFaqRequest request) {
        Faq faq = new Faq();
        faq.setQuestion(request.question());
        faq.setAnswerMd(request.answerMd());
        faq.setCategory(request.category());
        faq.setSortOrder(request.sortOrder());
        Faq saved = faqRepository.save(faq);
        emit(EventTypes.FAQ_CREATED, saved);
        return FaqResponse.from(saved);
    }

    @Transactional
    public FaqResponse update(UUID id, UpdateFaqRequest request) {
        Faq faq = getOrThrow(id);
        faq.setQuestion(request.question());
        faq.setAnswerMd(request.answerMd());
        faq.setCategory(request.category());
        faq.setSortOrder(request.sortOrder());
        Faq saved = faqRepository.save(faq);
        emit(EventTypes.FAQ_UPDATED, saved);
        return FaqResponse.from(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Faq faq = getOrThrow(id);
        faqRepository.delete(faq);
        outboxService.append(
                EventTypes.FAQ_DELETED,
                "faq",
                id,
                AuthSupport.currentActorSub(),
                AuthSupport.currentCorrelationId(),
                Map.of("question", faq.getQuestion(), "category", faq.getCategory()));
    }

    private Faq getOrThrow(UUID id) {
        return faqRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FAQ not found: " + id));
    }

    private void emit(String type, Faq faq) {
        outboxService.append(
                type,
                "faq",
                faq.getId(),
                AuthSupport.currentActorSub(),
                AuthSupport.currentCorrelationId(),
                Map.of("question", faq.getQuestion(), "category", faq.getCategory()));
    }
}
