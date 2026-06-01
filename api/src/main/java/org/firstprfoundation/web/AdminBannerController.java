package org.firstprfoundation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.firstprfoundation.service.BannerService;
import org.firstprfoundation.web.dto.BannerResponse;
import org.firstprfoundation.web.dto.CreateBannerRequest;
import org.firstprfoundation.web.dto.UpdateBannerRequest;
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

@Tag(name = "Admin banners", description = "Manage homepage banners")
@SecurityRequirement(name = "bearer-jwt")
@RestController
@RequestMapping("/api/v1/admin/banners")
@PreAuthorize("hasAnyRole('comms_editor', 'admin')")
public class AdminBannerController {

    private final BannerService bannerService;

    public AdminBannerController(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    @Operation(summary = "List all banners")
    @GetMapping
    public List<BannerResponse> list() {
        return bannerService.listAllForAdmin();
    }

    @Operation(summary = "Create banner")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BannerResponse create(@Valid @RequestBody CreateBannerRequest request) {
        return bannerService.create(request);
    }

    @Operation(summary = "Update banner")
    @PutMapping("/{id}")
    public BannerResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateBannerRequest request) {
        return bannerService.update(id, request);
    }
}
