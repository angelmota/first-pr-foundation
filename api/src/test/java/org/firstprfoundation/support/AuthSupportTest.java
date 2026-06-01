package org.firstprfoundation.support;

import org.firstprfoundation.config.CorrelationIdFilter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import static org.assertj.core.api.Assertions.assertThat;

class AuthSupportTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
        MDC.clear();
    }

    @Test
    void currentActorSub_jwtPrincipal_returnsSubject() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("keycloak-sub-123")
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));

        assertThat(AuthSupport.currentActorSub()).isEqualTo("keycloak-sub-123");
    }

    @Test
    void currentActorSub_noAuthentication_returnsSystem() {
        assertThat(AuthSupport.currentActorSub()).isEqualTo("system");
    }

    @Test
    void currentCorrelationId_mdcPresent_returnsMdcValue() {
        MDC.put(CorrelationIdFilter.MDC_KEY, "corr-test-123");

        assertThat(AuthSupport.currentCorrelationId()).isEqualTo("corr-test-123");
    }

    @Test
    void currentCorrelationId_missingMdc_returnsNonBlankUuid() {
        String correlationId = AuthSupport.currentCorrelationId();

        assertThat(correlationId).isNotBlank();
        assertThat(correlationId).matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }
}
