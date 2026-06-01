package org.firstprfoundation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static org.firstprfoundation.web.dto.ValidationLimits.ASSET_FILENAME_MAX;
import static org.firstprfoundation.web.dto.ValidationLimits.CONTENT_TYPE_MAX;

@Schema(name = "PresignUploadRequest")
public record PresignUploadRequest(
        @NotBlank @Size(max = ASSET_FILENAME_MAX) String filename,
        @NotBlank
        @Size(max = CONTENT_TYPE_MAX)
        @Pattern(regexp = "^image/[a-zA-Z0-9.+-]+$", message = "contentType must be an image MIME type")
        String contentType) {
}
