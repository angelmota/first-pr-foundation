package org.firstprfoundation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.firstprfoundation.service.AnnouncementService;
import org.firstprfoundation.web.dto.AnnouncementSummaryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Public announcements", description = "Published news items")
@RestController
@RequestMapping("/api/v1/public/announcements")
public class PublicAnnouncementController {

    private final AnnouncementService announcementService;

    public PublicAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @Operation(summary = "List published announcements")
    @GetMapping
    public List<AnnouncementSummaryResponse> listAnnouncements() {
        return announcementService.listPublished();
    }
}
