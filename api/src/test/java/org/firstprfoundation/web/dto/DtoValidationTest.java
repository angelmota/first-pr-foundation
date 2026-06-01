package org.firstprfoundation.web.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class DtoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @ParameterizedTest
    @MethodSource("validProgramCreateRequests")
    void createProgramRequest_validInput_passesValidation(CreateProgramRequest request) {
        assertThat(violations(request)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("invalidProgramCreateRequests")
    void createProgramRequest_invalidInput_failsValidation(CreateProgramRequest request, String field) {
        Set<ConstraintViolation<CreateProgramRequest>> violations = violations(request);

        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals(field));
    }

    @ParameterizedTest
    @MethodSource("validAnnouncementTitles")
    void createAnnouncementRequest_titleAtOrUnderMax_passes(String title) {
        var request = new CreateAnnouncementRequest(title, "Body", false);

        assertThat(violations(request)).isEmpty();
    }

    @Test
    void createAnnouncementRequest_titleOverMax_fails() {
        var request = new CreateAnnouncementRequest("x".repeat(ValidationLimits.TITLE_MAX + 1), "Body", false);

        assertThat(violations(request)).isNotEmpty();
    }

    @ParameterizedTest
    @MethodSource("validFaqRequests")
    void createFaqRequest_validInput_passesValidation(CreateFaqRequest request) {
        assertThat(violations(request)).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("invalidFaqRequests")
    void createFaqRequest_invalidInput_failsValidation(CreateFaqRequest request, String field) {
        Set<ConstraintViolation<CreateFaqRequest>> violations = violations(request);

        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals(field));
    }

    @Test
    void createBannerRequest_invalidSchedule_passesBeanValidation() {
        var request = new CreateBannerRequest(
                "Message",
                true,
                Instant.parse("2026-12-31T00:00:00Z"),
                Instant.parse("2026-01-01T00:00:00Z"));

        assertThat(violations(request)).isEmpty();
    }

    @Test
    void presignUploadRequest_filenameAtMax_passes() {
        var request = new PresignUploadRequest("f".repeat(ValidationLimits.ASSET_FILENAME_MAX), "image/png");

        assertThat(violations(request)).isEmpty();
    }

    @Test
    void presignUploadRequest_filenameOverMax_fails() {
        var request = new PresignUploadRequest("f".repeat(ValidationLimits.ASSET_FILENAME_MAX + 1), "image/png");

        assertThat(violations(request)).isNotEmpty();
    }

    private static Stream<Arguments> validProgramCreateRequests() {
        return Stream.of(
                Arguments.of(new CreateProgramRequest("valid-slug", "Title", "Summary", "# Body")),
                Arguments.of(new CreateProgramRequest(
                        "a".repeat(ValidationLimits.SLUG_MAX),
                        "t".repeat(ValidationLimits.TITLE_MAX),
                        "s".repeat(ValidationLimits.SUMMARY_MAX),
                        "b".repeat(ValidationLimits.BODY_MD_MAX))));
    }

    private static Stream<Arguments> invalidProgramCreateRequests() {
        return Stream.of(
                Arguments.of(new CreateProgramRequest("", "Title", "Summary", "# Body"), "slug"),
                Arguments.of(new CreateProgramRequest("Invalid_Slug", "Title", "Summary", "# Body"), "slug"),
                Arguments.of(new CreateProgramRequest("valid-slug", "", "Summary", "# Body"), "title"),
                Arguments.of(
                        new CreateProgramRequest(
                                "valid-slug",
                                "Title",
                                "Summary",
                                "b".repeat(ValidationLimits.BODY_MD_MAX + 1)),
                        "bodyMd"));
    }

    private static Stream<String> validAnnouncementTitles() {
        return Stream.of("Valid Title", "a", "x".repeat(ValidationLimits.TITLE_MAX));
    }

    private static Stream<CreateFaqRequest> validFaqRequests() {
        return Stream.of(
                new CreateFaqRequest("Question?", "Answer.", "Grants", 0),
                new CreateFaqRequest(
                        "q".repeat(ValidationLimits.FAQ_QUESTION_MAX),
                        "a".repeat(ValidationLimits.BODY_MD_MAX),
                        "c".repeat(ValidationLimits.FAQ_CATEGORY_MAX),
                        ValidationLimits.SORT_ORDER_MAX));
    }

    private static Stream<Arguments> invalidFaqRequests() {
        return Stream.of(
                Arguments.of(new CreateFaqRequest("", "Answer.", "Grants", 1), "question"),
                Arguments.of(new CreateFaqRequest("Question?", "Answer.", "", 1), "category"),
                Arguments.of(new CreateFaqRequest("Question?", "Answer.", "Grants", -1), "sortOrder"),
                Arguments.of(
                        new CreateFaqRequest("Question?", "Answer.", "Grants", ValidationLimits.SORT_ORDER_MAX + 1),
                        "sortOrder"));
    }

    private static <T> Set<ConstraintViolation<T>> violations(T target) {
        return validator.validate(target);
    }
}
