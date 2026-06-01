package org.firstprfoundation.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void handleNotFound_returns404WithMessage() {
        ProblemDetail detail = handler.handleNotFound(new ResourceNotFoundException("Program not found: missing"));

        assertThat(detail.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(detail.getDetail()).isEqualTo("Program not found: missing");
    }

    @Test
    void handleConflict_returns409WithMessage() {
        ProblemDetail detail = handler.handleConflict(new ConflictException("Program slug already exists: dup"));

        assertThat(detail.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(detail.getDetail()).isEqualTo("Program slug already exists: dup");
    }

    @Test
    void handleAccessDenied_returns403WithFixedDetail() {
        ProblemDetail detail = handler.handleAccessDenied(new AccessDeniedException("denied"));

        assertThat(detail.getStatus()).isEqualTo(HttpStatus.FORBIDDEN.value());
        assertThat(detail.getDetail()).isEqualTo("Access denied");
    }

    @Test
    void handleValidation_returns400WithFieldMessages() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "createProgramRequest");
        bindingResult.addError(new FieldError("createProgramRequest", "slug", "must match kebab-case"));
        bindingResult.addError(new FieldError("createProgramRequest", "title", "must not be blank"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ProblemDetail detail = handler.handleValidation(ex);

        assertThat(detail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(detail.getDetail()).contains("slug: must match kebab-case");
        assertThat(detail.getDetail()).contains("title: must not be blank");
    }

    @Test
    void handleIllegalState_returns400WithMessage() {
        ProblemDetail detail = handler.handleIllegalState(new IllegalStateException("Banner end date invalid"));

        assertThat(detail.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(detail.getDetail()).isEqualTo("Banner end date invalid");
    }
}
