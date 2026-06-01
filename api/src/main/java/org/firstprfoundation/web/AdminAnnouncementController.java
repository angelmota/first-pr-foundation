package org.firstprfoundation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.firstprfoundation.service.AnnouncementService;
import org.firstprfoundation.web.dto.AnnouncementDetailResponse;
import org.firstprfoundation.web.dto.CreateAnnouncementRequest;
import org.firstprfoundation.web.dto.UpdateAnnouncementRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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

@Tag(name = "Admin announcements", description = "Create, update, and publish announcements")
@SecurityRequirement(name = "bearer-jwt")
@RestController
@RequestMapping("/api/v1/admin/announcements")
@PreAuthorize("hasAnyRole('comms_editor', 'admin')")
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    public AdminAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @Operation(summary = "List all announcements")
    @GetMapping
    public List<AnnouncementDetailResponse> list() {
        return announcementService.listAllForAdmin();
    }

    @Operation(summary = "Create announcement draft")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnnouncementDetailResponse create(@Valid @RequestBody CreateAnnouncementRequest request) {
        return announcementService.create(request);
    }

    @Operation(summary = "Update announcement draft")
    @PutMapping("/{id}")
    public AnnouncementDetailResponse update(
            @PathVariable UUID id, @Valid @RequestBody UpdateAnnouncementRequest request) {
        return announcementService.update(id, request);
    }

    @Operation(summary = "Publish announcement", description = "Requires publisher or admin role.")
    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('publisher', 'admin')")
    public AnnouncementDetailResponse publish(@PathVariable UUID id) {
        return announcementService.publish(id);
    }
}
