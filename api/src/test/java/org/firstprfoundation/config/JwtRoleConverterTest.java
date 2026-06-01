package org.firstprfoundation.config;

import org.junit.jupiter.api.Test;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class JwtRoleConverterTest {

    private final Converter<Jwt, AbstractAuthenticationToken> converter =
            new JwtRoleConverter().jwtAuthenticationConverter();

    @Test
    void convert_realmRoles_addsRolePrefixedAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("editor@fpr.demo")
                .claim("realm_access", Map.of("roles", List.of("comms_editor", "publisher")))
                .build();

        AbstractAuthenticationToken authentication = converter.convert(jwt);

        assertThat(authentication.getAuthorities())
                .contains(
                        new SimpleGrantedAuthority("ROLE_comms_editor"),
                        new SimpleGrantedAuthority("ROLE_publisher"));
    }

    @Test
    void convert_missingRealmAccess_returnsOnlyScopeAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("anonymous")
                .build();

        AbstractAuthenticationToken authentication = converter.convert(jwt);

        assertThat(authentication.getAuthorities()).noneMatch(a -> a.getAuthority().startsWith("ROLE_"));
    }

    @Test
    void convert_ignoresNonStringRoleEntries() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user")
                .claim("realm_access", Map.of("roles", List.of("admin", 42, "publisher")))
                .build();

        AbstractAuthenticationToken authentication = converter.convert(jwt);

        assertThat(authentication.getAuthorities())
                .extracting(Object::toString)
                .contains("ROLE_admin", "ROLE_publisher");
    }
}
