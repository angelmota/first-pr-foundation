package org.firstprfoundation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import static org.firstprfoundation.web.dto.ValidationLimits.BODY_MD_MAX;
import static org.firstprfoundation.web.dto.ValidationLimits.SUMMARY_MAX;
import static org.firstprfoundation.web.dto.ValidationLimits.TITLE_MAX;

@Schema(name = "UpdateProgramRequest")
public record UpdateProgramRequest(
        @NotBlank @Size(max = TITLE_MAX) String title,
        @NotBlank @Size(max = SUMMARY_MAX) String summary,
        @NotBlank @Size(max = BODY_MD_MAX) String bodyMd) {
}
