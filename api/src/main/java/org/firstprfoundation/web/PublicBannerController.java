package org.firstprfoundation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.firstprfoundation.exception.ResourceNotFoundException;
import org.firstprfoundation.service.BannerService;
import org.firstprfoundation.web.dto.BannerResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Public banners", description = "Active homepage banner")
@RestController
@RequestMapping("/api/v1/public/banners")
public class PublicBannerController {

    private final BannerService bannerService;

    public PublicBannerController(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    @Operation(summary = "Get active banner", description = "Returns the current banner if within its schedule.")
    @GetMapping("/active")
    public BannerResponse getActiveBanner() {
        BannerResponse active = bannerService.getActive();
        if (active == null) {
            throw new ResourceNotFoundException("No active banner");
        }
        return active;
    }
}
