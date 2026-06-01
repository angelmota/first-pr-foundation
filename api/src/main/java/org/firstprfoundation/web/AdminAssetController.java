package org.firstprfoundation.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.firstprfoundation.service.AssetService;
import org.firstprfoundation.web.dto.PresignUploadRequest;
import org.firstprfoundation.web.dto.PresignUploadResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin assets", description = "MinIO presigned upload URLs")
@SecurityRequirement(name = "bearer-jwt")
@RestController
@RequestMapping("/api/v1/admin/assets")
@PreAuthorize("hasAnyRole('program_manager', 'admin')")
public class AdminAssetController {

    private final AssetService assetService;

    public AdminAssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @Operation(summary = "Presign hero image upload", description = "Returns a short-lived PUT URL for MinIO.")
    @PostMapping("/presign-upload")
    public PresignUploadResponse presignUpload(@Valid @RequestBody PresignUploadRequest request) {
        return assetService.presignUpload(request);
    }
}
