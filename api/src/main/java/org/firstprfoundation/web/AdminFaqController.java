package org.firstprfoundation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.firstprfoundation.service.FaqService;
import org.firstprfoundation.web.dto.CreateFaqRequest;
import org.firstprfoundation.web.dto.FaqResponse;
import org.firstprfoundation.web.dto.UpdateFaqRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Admin FAQs", description = "Manage frequently asked questions")
@SecurityRequirement(name = "bearer-jwt")
@RestController
@RequestMapping("/api/v1/admin/faqs")
@PreAuthorize("hasAnyRole('comms_editor', 'admin')")
public class AdminFaqController {

    private final FaqService faqService;

    public AdminFaqController(FaqService faqService) {
        this.faqService = faqService;
    }

    @Operation(summary = "List all FAQs")
    @GetMapping
    public List<FaqResponse> list() {
        return faqService.listAllForAdmin();
    }

    @Operation(summary = "Create FAQ")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FaqResponse create(@Valid @RequestBody CreateFaqRequest request) {
        return faqService.create(request);
    }

    @Operation(summary = "Update FAQ")
    @PutMapping("/{id}")
    public FaqResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateFaqRequest request) {
        return faqService.update(id, request);
    }

    @Operation(summary = "Delete FAQ", description = "Admin role only.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('admin')")
    public void delete(@PathVariable UUID id) {
        faqService.delete(id);
    }
}
