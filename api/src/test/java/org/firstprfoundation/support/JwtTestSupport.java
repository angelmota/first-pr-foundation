package org.firstprfoundation.support;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;

import java.util.Arrays;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

/**
 * JWT helpers for {@code MockMvc} RBAC tests.
 * Role names may be passed with or without the {@code ROLE_} prefix.
 */
public final class JwtTestSupport {

    private JwtTestSupport() {
    }

    public static SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor withRoles(String... roles) {
        var authorities = Arrays.stream(roles)
                .map(JwtTestSupport::toAuthority)
                .map(SimpleGrantedAuthority::new)
                .toArray(SimpleGrantedAuthority[]::new);
        return jwt().authorities(authorities);
    }

    private static String toAuthority(String role) {
        return role.startsWith("ROLE_") ? role : "ROLE_" + role;
    }
}
