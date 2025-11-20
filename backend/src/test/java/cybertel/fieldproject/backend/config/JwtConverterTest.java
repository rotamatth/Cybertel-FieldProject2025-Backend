package cybertel.fieldproject.backend.config;

import cybertel.fieldproject.backend.configuration.JwtConverter;
import cybertel.fieldproject.backend.support.JwtTestUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class JwtConverterTest {

    private final JwtConverter jwtConverter = new JwtConverter();

    @AfterEach
    void reset() {
        ReflectionTestUtils.setField(jwtConverter, "principalAttribute", null);
        ReflectionTestUtils.setField(jwtConverter, "resourceId", null);
    }

    @Test
    @DisplayName("convert() uses 'sub' claim as principal when principalAttribute is null")
    void convertUsesSubClaimWhenPrincipalAttributeIsNull() {
        // given: a JWT with only the 'sub' claim set
        Jwt jwt = JwtTestUtils.jwt(builder ->
                builder.claim("sub", "user-subject-id"));

        // when
        AbstractAuthenticationToken authentication = jwtConverter.convert(jwt);

        // then
        assertThat(authentication).isNotNull();
        assertThat(authentication.getName()).isEqualTo("user-subject-id");
    }

    @Test
    @DisplayName("convert() uses configured principalAttribute when it is set")
    void convertUsesConfiguredPrincipalAttributeWhenNotNull() {
        // given: configure converter to use 'preferred_username' as principal
        ReflectionTestUtils.setField(jwtConverter, "principalAttribute", "preferred_username");

        Jwt jwt = JwtTestUtils.jwt(builder -> {
            builder.claim("sub", "user-subject-id");
            builder.claim("preferred_username", "my-username");
        });

        // when
        AbstractAuthenticationToken authentication = jwtConverter.convert(jwt);

        // then
        Assertions.assertNotNull(authentication);
        assertThat(authentication.getName()).isEqualTo("my-username");
    }

    @Test
    @DisplayName("convert() returns empty resource authorities when resource_access claim is missing")
    void convertReturnsNoResourceAuthoritiesWhenResourceAccessMissing() {
        // given: JWT without resource_access claim
        ReflectionTestUtils.setField(jwtConverter, "resourceId", "backend-api");

        Jwt jwt = JwtTestUtils.jwt(builder ->
                builder.claim("sub", "user-subject-id"));

        // when
        AbstractAuthenticationToken authentication = jwtConverter.convert(jwt);

        // then: there should be no ROLE_ authorities coming from resource_access
        Assertions.assertNotNull(authentication);
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        assertThat(filterRoleAuthorities(authorities)).isEmpty();
    }

    @Test
    @DisplayName("convert() returns empty resource authorities when client entry is missing")
    void convertReturnsNoResourceAuthoritiesWhenClientEntryMissing() {
        // given: JWT with resource_access but without the configured client id
        ReflectionTestUtils.setField(jwtConverter, "resourceId", "backend-api");

        Map<String, Object> otherClient = Map.of("roles", List.of("user"));

        Jwt jwt = JwtTestUtils.jwt(builder -> {
            builder.claim("sub", "user-subject-id");
            builder.claim("resource_access", Map.of("other-client", otherClient));
        });

        // when
        AbstractAuthenticationToken authentication = jwtConverter.convert(jwt);

        // then
        Assertions.assertNotNull(authentication);
        assertThat(filterRoleAuthorities(authentication.getAuthorities())).isEmpty();
    }

    @Test
    @DisplayName("convert() maps Keycloak resource roles to ROLE_ authorities when present")
    void convertMapsResourceRolesToAuthorities() {
        // given: JWT with resource_access entry for the configured client
        ReflectionTestUtils.setField(jwtConverter, "resourceId", "backend-api");

        Map<String, Object> backendClient = Map.of(
                "roles", List.of("farmer", "admin")
        );

        Jwt jwt = JwtTestUtils.jwt(builder -> {
            builder.claim("sub", "user-subject-id");
            builder.claim("resource_access", Map.of("backend-api", backendClient));
        });

        // when
        AbstractAuthenticationToken authentication = jwtConverter.convert(jwt);

        // then
        Collection<String> roleAuthorities = filterRoleAuthorities(authentication.getAuthorities());
        assertThat(roleAuthorities)
                .containsExactlyInAnyOrder("ROLE_farmer", "ROLE_admin");
    }

    /**
     * Helper: keep only ROLE_* authorities and return their names.
     */
    private static Collection<String> filterRoleAuthorities(Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .collect(Collectors.toSet());
    }
}