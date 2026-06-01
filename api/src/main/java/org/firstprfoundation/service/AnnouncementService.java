package org.firstprfoundation.service;

import org.firstprfoundation.domain.Announcement;
import org.firstprfoundation.domain.AnnouncementRepository;
import org.firstprfoundation.domain.ProgramStatus;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.exception.ResourceNotFoundException;
import org.firstprfoundation.support.AuthSupport;
import org.firstprfoundation.web.dto.AnnouncementDetailResponse;
import org.firstprfoundation.web.dto.AnnouncementMapper;
import org.firstprfoundation.web.dto.AnnouncementSummaryResponse;
import org.firstprfoundation.web.dto.CreateAnnouncementRequest;
import org.firstprfoundation.web.dto.UpdateAnnouncementRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final OutboxService outboxService;
    private final Clock clock;

    public AnnouncementService(
            AnnouncementRepository announcementRepository, OutboxService outboxService, Clock clock) {
        this.announcementRepository = announcementRepository;
        this.outboxService = outboxService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<AnnouncementSummaryResponse> listPublished() {
        return announcementRepository.findPublished(ProgramStatus.PUBLISHED, clock.instant()).stream()
                .map(AnnouncementMapper::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDetailResponse> listAllForAdmin() {
        return announcementRepository.findAll().stream()
                .sorted((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()))
                .map(AnnouncementMapper::toDetail)
                .toList();
    }

    @Transactional
    public AnnouncementDetailResponse create(CreateAnnouncementRequest request) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.title());
        announcement.setBodyMd(request.bodyMd());
        announcement.setPinned(request.pinned());
        announcement.setStatus(ProgramStatus.DRAFT);
        Announcement saved = announcementRepository.save(announcement);
        emit(EventTypes.ANNOUNCEMENT_CREATED, saved);
        return AnnouncementMapper.toDetail(saved);
    }

    @Transactional
    public AnnouncementDetailResponse update(UUID id, UpdateAnnouncementRequest request) {
        Announcement announcement = getOrThrow(id);
        if (announcement.getStatus() == ProgramStatus.ARCHIVED) {
            throw new IllegalStateException("Archived announcements cannot be edited");
        }
        announcement.setTitle(request.title());
        announcement.setBodyMd(request.bodyMd());
        announcement.setPinned(request.pinned());
        Announcement saved = announcementRepository.save(announcement);
        emit(EventTypes.ANNOUNCEMENT_UPDATED, saved);
        return AnnouncementMapper.toDetail(saved);
    }

    @Transactional
    public AnnouncementDetailResponse publish(UUID id) {
        Announcement announcement = getOrThrow(id);
        announcement.setStatus(ProgramStatus.PUBLISHED);
        announcement.setPublishedAt(clock.instant());
        Announcement saved = announcementRepository.save(announcement);
        emit(EventTypes.ANNOUNCEMENT_PUBLISHED, saved);
        return AnnouncementMapper.toDetail(saved);
    }

    private Announcement getOrThrow(UUID id) {
        return announcementRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found: " + id));
    }

    private void emit(String type, Announcement announcement) {
        outboxService.append(
                type,
                "announcement",
                announcement.getId(),
                AuthSupport.currentActorSub(),
                AuthSupport.currentCorrelationId(),
                Map.of("title", announcement.getTitle(), "pinned", announcement.isPinned()));
    }
}
