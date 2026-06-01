package org.firstprfoundation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

import static org.firstprfoundation.web.dto.ValidationLimits.BANNER_MESSAGE_MAX;

@Schema(name = "CreateBannerRequest")
public record CreateBannerRequest(
        @NotBlank @Size(max = BANNER_MESSAGE_MAX) String message,
        boolean active,
        @NotNull Instant startsAt,
        @NotNull Instant endsAt) {
}
