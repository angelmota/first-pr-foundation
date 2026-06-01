package org.firstprfoundation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.firstprfoundation.domain.OutboxEventRepository;
import org.firstprfoundation.events.EventTypes;
import org.firstprfoundation.support.OutboxAssertions;
import org.firstprfoundation.support.TestSeedIds;
import org.firstprfoundation.web.dto.CreateBannerRequest;
import org.firstprfoundation.web.dto.UpdateBannerRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BannerServiceTest {

    private static final Instant WINDOW_START = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant WINDOW_END = Instant.parse("2026-12-31T23:59:59Z");

    @Autowired
    private BannerService bannerService;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getActive_withinSchedule_returnsSeedBanner() {
        assertThat(bannerService.getActive()).isNotNull();
        assertThat(bannerService.getActive().message())
                .contains("Spring grant applications open March 1");
    }

    @Test
    void create_inactiveBanner_emitsCreatedNotActivated() throws Exception {
        long before = outboxEventRepository.count();

        var created = bannerService.create(
                new CreateBannerRequest(
                        "Inactive test banner",
                        false,
                        WINDOW_START,
                        WINDOW_END));

        assertThat(created.active()).isFalse();
        assertThat(outboxEventRepository.count()).isEqualTo(before + 1);
        OutboxAssertions.assertEnvelopeSchema(
                objectMapper,
                outboxEventRepository.findAll().getLast(),
                EventTypes.BANNER_CREATED,
                "banner");
    }

    @Test
    void create_activeBanner_emitsActivatedEvent() throws Exception {
        var created = bannerService.create(
                new CreateBannerRequest("Active test banner", true, WINDOW_START, WINDOW_END));

        assertThat(created.active()).isTrue();
        assertThat(outboxEventRepository.findAll().stream()
                        .anyMatch(e -> EventTypes.BANNER_ACTIVATED.equals(e.getEventType())))
                .isTrue();
    }

    @Test
    void create_invalidSchedule_throwsIllegalState() {
        assertThatThrownBy(() -> bannerService.create(
                        new CreateBannerRequest(
                                "Bad dates",
                                true,
                                WINDOW_END,
                                WINDOW_START)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("end date");
    }

    @Test
    void update_deactivateBanner_emitsDeactivatedEvent() throws Exception {
        bannerService.update(
                TestSeedIds.ACTIVE_BANNER,
                new UpdateBannerRequest(
                        "Spring grant applications open March 1 — visit Programs to learn more.",
                        false,
                        WINDOW_START,
                        WINDOW_END));

        assertThat(outboxEventRepository.findAll().stream()
                        .anyMatch(e -> EventTypes.BANNER_DEACTIVATED.equals(e.getEventType())))
                .isTrue();
    }
}
