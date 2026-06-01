package org.firstprfoundation.config;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void doFilter_clientHeader_echoedInResponseAndMdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/public/programs");
        request.addHeader(CorrelationIdFilter.HEADER, "corr-client-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcDuringRequest = new AtomicReference<>();

        filter.doFilter(request, response, recordingChain(mdcDuringRequest));

        assertThat(mdcDuringRequest.get()).isEqualTo("corr-client-123");
        assertThat(response.getHeader(CorrelationIdFilter.HEADER)).isEqualTo("corr-client-123");
        assertThat(MDC.get(CorrelationIdFilter.MDC_KEY)).isNull();
    }

    @Test
    void doFilter_missingHeader_generatesUuidAndEchoes() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/public/programs");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcDuringRequest = new AtomicReference<>();

        filter.doFilter(request, response, recordingChain(mdcDuringRequest));

        assertThat(mdcDuringRequest.get()).isNotBlank();
        assertThat(mdcDuringRequest.get())
                .matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
        assertThat(response.getHeader(CorrelationIdFilter.HEADER)).isEqualTo(mdcDuringRequest.get());
        assertThat(MDC.get(CorrelationIdFilter.MDC_KEY)).isNull();
    }

    @Test
    void doFilter_blankHeader_generatesUuid() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/public/programs");
        request.addHeader(CorrelationIdFilter.HEADER, "   ");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcDuringRequest = new AtomicReference<>();

        filter.doFilter(request, response, recordingChain(mdcDuringRequest));

        assertThat(mdcDuringRequest.get()).isNotEqualTo("   ");
        assertThat(response.getHeader(CorrelationIdFilter.HEADER)).isEqualTo(mdcDuringRequest.get());
    }

    private static FilterChain recordingChain(AtomicReference<String> mdcDuringRequest) {
        return (request, response) -> mdcDuringRequest.set(MDC.get(CorrelationIdFilter.MDC_KEY));
    }
}
