package cybertel.fieldproject.backend.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;


import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * Converts a Keycloak-issued {@link Jwt} into a Spring Security authentication token.
 *
 * This converter:
 * - Extracts standard authorities from JWT claims.
 * - Adds Keycloak resource roles (client-level roles).
 * - Defines which claim to use as the authentication principal.
 */
@Component
public class JwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    /** Built-in converter that extracts standard JWT authorities (e.g., scope_ claims). */
    private final JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter =
            new JwtGrantedAuthoritiesConverter();

    /** Name of the claim used as the authentication principal (e.g., preferred_username). */
    @Value("${jwt.auth.converter.principal-attribute}")
    private String principalAttribute;

    /** Client or resource ID within Keycloak from which roles should be extracted. */
    @Value("${jwt.auth.converter.resource-id}")
    private String resourceId;

    /**
     * Converts a {@link Jwt} into a {@link JwtAuthenticationToken}.
     * Combines default authorities with Keycloak resource roles.
     *
     * @param jwt the JWT to convert
     * @return an authentication token containing authorities and principal information
     */
    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {

        Collection<GrantedAuthority> authorities = Stream.concat(
                jwtGrantedAuthoritiesConverter.convert(jwt).stream(),
                extractResourceRoles(jwt).stream()
        ).collect(Collectors.toSet());

        return new JwtAuthenticationToken(
                jwt,
                authorities,
                getPrincipleClaimName(jwt)
        );
    }

    /**
     * Determines which claim to use as the principal identifier.
     * Defaults to 'sub' unless overridden via configuration.
     *
     * @param jwt the JWT being processed
     * @return the value of the configured principal claim
     */
    private String getPrincipleClaimName(Jwt jwt) {
        String claimName = JwtClaimNames.SUB;
        if (principalAttribute != null) {
            claimName = principalAttribute;
        }
        return jwt.getClaim(claimName);
    }

    /**
     * Extracts Keycloak resource-level roles from the 'resource_access' claim.
     *
     * @param jwt the JWT containing resource roles
     * @return a collection of authorities representing the user's roles
     */
    private Collection<? extends GrantedAuthority> extractResourceRoles(Jwt jwt) {
        Map<String, Object> resourceAccess;
        Map<String, Object> resource;
        Collection<String> resourceRoles;
        if (jwt.getClaim("resource_access") == null) {
            return Set.of();
        }
        resourceAccess = jwt.getClaim("resource_access");

        if (resourceAccess.get(resourceId) == null) {
            return Set.of();
        }
        resource = (Map<String, Object>) resourceAccess.get(resourceId);

        resourceRoles = (Collection<String>) resource.get("roles");

        return resourceRoles
                .stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toSet());
    }
}
