package org.firstprfoundation.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import static org.firstprfoundation.web.dto.ValidationLimits.BODY_MD_MAX;
import static org.firstprfoundation.web.dto.ValidationLimits.FAQ_CATEGORY_MAX;
import static org.firstprfoundation.web.dto.ValidationLimits.FAQ_QUESTION_MAX;
import static org.firstprfoundation.web.dto.ValidationLimits.SORT_ORDER_MAX;

@Schema(name = "CreateFaqRequest")
public record CreateFaqRequest(
        @NotBlank @Size(max = FAQ_QUESTION_MAX) String question,
        @NotBlank @Size(max = BODY_MD_MAX) String answerMd,
        @NotBlank @Size(max = FAQ_CATEGORY_MAX) String category,
        @Min(0) @Max(SORT_ORDER_MAX) int sortOrder) {
}
