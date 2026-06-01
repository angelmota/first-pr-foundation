package org.firstprfoundation.web;

import org.firstprfoundation.domain.BannerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class PublicBannerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BannerRepository bannerRepository;

    @Test
    void getActiveBanner_withinSchedule_returnsActiveBanner() throws Exception {
        mockMvc.perform(get("/api/v1/public/banners/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Spring grant applications open March 1 — visit Programs to learn more."))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void getActiveBanner_noActiveBanner_returns404() throws Exception {
        bannerRepository.findAll().forEach(banner -> {
            banner.setActive(false);
            bannerRepository.save(banner);
        });

        mockMvc.perform(get("/api/v1/public/banners/active"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No active banner"));
    }
}
