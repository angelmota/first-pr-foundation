package org.firstprfoundation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import static org.firstprfoundation.web.dto.ValidationLimits.ASSET_KEY_MAX;

@Schema(name = "AttachHeroRequest")
public record AttachHeroRequest(@NotBlank @Size(max = ASSET_KEY_MAX) String assetKey) {
}
