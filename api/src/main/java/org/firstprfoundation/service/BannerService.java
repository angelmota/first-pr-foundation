package org.firstprfoundation.service;

import org.firstprfoundation.domain.Banner;
import org.firstprfoundation.domain.BannerRepository;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.exception.ResourceNotFoundException;
import org.firstprfoundation.support.AuthSupport;
import org.firstprfoundation.web.dto.BannerResponse;
import org.firstprfoundation.web.dto.CreateBannerRequest;
import org.firstprfoundation.web.dto.UpdateBannerRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class BannerService {

    private final BannerRepository bannerRepository;
    private final OutboxService outboxService;
    private final Clock clock;

    public BannerService(
            BannerRepository bannerRepository, OutboxService outboxService, Clock clock) {
        this.bannerRepository = bannerRepository;
        this.outboxService = outboxService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public BannerResponse getActive() {
        return bannerRepository
                .findActive(clock.instant())
                .map(BannerResponse::from)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<BannerResponse> listAllForAdmin() {
        return bannerRepository.findAll().stream()
                .sorted((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()))
                .map(BannerResponse::from)
                .toList();
    }

    @Transactional
    public BannerResponse create(CreateBannerRequest request) {
        validateSchedule(request.startsAt(), request.endsAt());
        Banner banner = new Banner();
        banner.setMessage(request.message());
        banner.setActive(request.active());
        banner.setStartsAt(request.startsAt());
        banner.setEndsAt(request.endsAt());
        Banner saved = bannerRepository.save(banner);
        emit(saved.isActive() ? EventTypes.BANNER_ACTIVATED : EventTypes.BANNER_CREATED, saved);
        return BannerResponse.from(saved);
    }

    @Transactional
    public BannerResponse update(UUID id, UpdateBannerRequest request) {
        validateSchedule(request.startsAt(), request.endsAt());
        Banner banner = getOrThrow(id);
        boolean wasActive = banner.isActive();
        banner.setMessage(request.message());
        banner.setActive(request.active());
        banner.setStartsAt(request.startsAt());
        banner.setEndsAt(request.endsAt());
        Banner saved = bannerRepository.save(banner);
        emit(EventTypes.BANNER_UPDATED, saved);
        if (!wasActive && saved.isActive()) {
            emit(EventTypes.BANNER_ACTIVATED, saved);
        } else if (wasActive && !saved.isActive()) {
            emit(EventTypes.BANNER_DEACTIVATED, saved);
        }
        return BannerResponse.from(saved);
    }

    private Banner getOrThrow(UUID id) {
        return bannerRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banner not found: " + id));
    }

    private void emit(String type, Banner banner) {
        outboxService.append(
                type,
                "banner",
                banner.getId(),
                AuthSupport.currentActorSub(),
                AuthSupport.currentCorrelationId(),
                Map.of("message", banner.getMessage(), "active", banner.isActive()));
    }

    private static void validateSchedule(java.time.Instant startsAt, java.time.Instant endsAt) {
        if (startsAt.isAfter(endsAt)) {
            throw new IllegalStateException("Banner end date must be on or after the start date");
        }
    }
}
