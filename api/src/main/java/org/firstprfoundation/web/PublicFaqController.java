package org.firstprfoundation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.firstprfoundation.service.FaqService;
import org.firstprfoundation.web.dto.FaqResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Public FAQs", description = "Published frequently asked questions")
@RestController
@RequestMapping("/api/v1/public/faqs")
public class PublicFaqController {

    private final FaqService faqService;

    public PublicFaqController(FaqService faqService) {
        this.faqService = faqService;
    }

    @Operation(summary = "List all FAQs")
    @GetMapping
    public List<FaqResponse> listFaqs() {
        return faqService.listPublic();
    }
}
