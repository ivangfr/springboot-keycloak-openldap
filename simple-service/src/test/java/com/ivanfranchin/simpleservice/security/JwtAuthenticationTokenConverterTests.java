package com.ivanfranchin.simpleservice.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(JwtAuthenticationTokenConverter.class)
@TestPropertySource(
    properties = {
      "jwt.auth.converter.resource-id=simple-service",
      "jwt.auth.converter.principal-attribute=preferred_username"
    })
class JwtAuthenticationTokenConverterTests {

  @Autowired private JwtAuthenticationTokenConverter converter;

  @Test
  void convertShouldMapResourceRolesToAuthorities() {
    Jwt jwt =
        createJwtBuilder()
            .subject("ivan")
            .claim(
                "resource_access",
                Map.of("simple-service", Map.of("roles", List.of("USER", "ADMIN"))))
            .build();

    JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwt);

    assertThat(token.getAuthorities())
        .extracting(GrantedAuthority::getAuthority)
        .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
  }

  @Test
  void convertShouldReturnNoRolesWhenResourceAccessIsMissing() {
    Jwt jwt = createJwtBuilder().subject("ivan").build();

    JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwt);

    assertThat(token.getAuthorities()).extracting(GrantedAuthority::getAuthority).isEmpty();
  }

  @Test
  void convertShouldUsePrincipalAttributeForName() {
    Jwt jwt =
        createJwtBuilder().subject("ivan-subject").claim("preferred_username", "ivan").build();

    JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwt);

    assertThat(token.getName()).isEqualTo("ivan");
  }

  @Test
  void convertShouldFallBackToSubjectWhenPrincipalClaimMissing() {
    Jwt jwt = createJwtBuilder().subject("ivan").build();

    JwtAuthenticationToken token = (JwtAuthenticationToken) converter.convert(jwt);

    assertThat(token.getName()).isEqualTo("ivan");
  }

  private static Jwt.Builder createJwtBuilder() {
    return Jwt.withTokenValue("token")
        .header("alg", "none")
        .issuedAt(Instant.now())
        .expiresAt(Instant.now().plusSeconds(60));
  }
}
