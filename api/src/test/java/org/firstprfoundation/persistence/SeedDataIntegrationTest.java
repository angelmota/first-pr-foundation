package org.firstprfoundation.persistence;

import org.firstprfoundation.domain.AnnouncementRepository;
import org.firstprfoundation.domain.BannerRepository;
import org.firstprfoundation.domain.FaqRepository;
import org.firstprfoundation.domain.ProgramRepository;
import org.firstprfoundation.domain.ProgramStatus;
import org.firstprfoundation.support.TestSeedIds;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SeedDataIntegrationTest {

    @Autowired
    private ProgramRepository programRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private FaqRepository faqRepository;

    @Autowired
    private BannerRepository bannerRepository;

    @Test
    void seedPrograms_matchStableIds() {
        assertThat(programRepository.findById(TestSeedIds.COMMUNITY_GRANTS_PROGRAM))
                .get()
                .satisfies(program -> {
                    assertThat(program.getSlug()).isEqualTo("community-grants");
                    assertThat(program.getStatus()).isEqualTo(ProgramStatus.PUBLISHED);
                });
        assertThat(programRepository.findById(TestSeedIds.PARTNERSHIP_NETWORK_PROGRAM))
                .get()
                .extracting(program -> program.getSlug())
                .isEqualTo("partnership-network");
        assertThat(programRepository.findById(TestSeedIds.YOUTH_LEADERSHIP_PROGRAM))
                .get()
                .satisfies(program -> {
                    assertThat(program.getSlug()).isEqualTo("youth-leadership");
                    assertThat(program.getStatus()).isEqualTo(ProgramStatus.DRAFT);
                });
        assertThat(programRepository.findById(TestSeedIds.CIVIC_EDUCATION_PROGRAM))
                .get()
                .extracting(program -> program.getSlug())
                .isEqualTo("civic-education");
        assertThat(programRepository.findById(TestSeedIds.RURAL_HEALTH_GRANTS_PROGRAM))
                .get()
                .extracting(program -> program.getSlug())
                .isEqualTo("rural-health-grants");
        assertThat(programRepository.count()).isEqualTo(5);
    }

    @Test
    void seedAnnouncements_matchStableIds() {
        assertThat(announcementRepository.findById(TestSeedIds.SPRING_GRANT_ANNOUNCEMENT))
                .get()
                .satisfies(announcement -> {
                    assertThat(announcement.getTitle()).isEqualTo("Spring Grant Cycle Opens March 1");
                    assertThat(announcement.isPinned()).isTrue();
                });
        assertThat(announcementRepository.findById(TestSeedIds.DRAFT_SUMMER_ANNOUNCEMENT))
                .get()
                .satisfies(announcement -> {
                    assertThat(announcement.getStatus()).isEqualTo(ProgramStatus.DRAFT);
                    assertThat(announcement.getPublishedAt()).isNull();
                });
        assertThat(announcementRepository.count()).isEqualTo(4);
    }

    @Test
    void seedFaqs_matchStableIds() {
        assertThat(faqRepository.findById(TestSeedIds.GENERAL_FAQ))
                .get()
                .satisfies(faq -> {
                    assertThat(faq.getQuestion()).isEqualTo("Who can apply for a community grant?");
                    assertThat(faq.getCategory()).isEqualTo("Grants");
                    assertThat(faq.getSortOrder()).isEqualTo(1);
                });
        assertThat(faqRepository.count()).isEqualTo(5);
    }

    @Test
    void seedBanners_matchStableIds() {
        assertThat(bannerRepository.findById(TestSeedIds.ACTIVE_BANNER))
                .get()
                .satisfies(banner -> {
                    assertThat(banner.isActive()).isTrue();
                    assertThat(banner.getMessage()).contains("Spring grant applications open March 1");
                });
        assertThat(bannerRepository.count()).isEqualTo(2);
    }
}
