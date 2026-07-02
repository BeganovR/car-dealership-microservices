package ru.BeganovR.order.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakJwtAuthConverterTest {

    private final KeycloakJwtAuthConverter converter = new KeycloakJwtAuthConverter();

    @Test
    void mapsClientRoleToUser() {
        Jwt jwt = buildJwtWithRoles(List.of("CLIENT"));
        Collection<GrantedAuthority> authorities = converter.convert(jwt).getAuthorities();
        assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER");
    }

    @Test
    void mapsSystemAdminRoleToAdmin() {
        Jwt jwt = buildJwtWithRoles(List.of("SYSTEM_ADMIN"));
        Collection<GrantedAuthority> authorities = converter.convert(jwt).getAuthorities();
        assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void keepsKnownRolesUnchanged() {
        Jwt jwt = buildJwtWithRoles(List.of("MANAGER", "WAREHOUSE_ADMIN"));
        Collection<GrantedAuthority> authorities = converter.convert(jwt).getAuthorities();
        assertThat(authorities).extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_MANAGER", "ROLE_WAREHOUSE_ADMIN");
    }

    @Test
    void emptyRealmAccessProducesNoAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-id")
                .build();
        Collection<GrantedAuthority> authorities = converter.convert(jwt).getAuthorities();
        assertThat(authorities).isEmpty();
    }

    private Jwt buildJwtWithRoles(List<String> roles) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-id")
                .claim("realm_access", Map.of("roles", roles))
                .build();
    }
}
