package com.ivanfranchin.simpleservice.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ivanfranchin.simpleservice.security.JwtAuthenticationTokenConverter;
import com.ivanfranchin.simpleservice.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SimpleServiceController.class)
@Import({SecurityConfig.class, JwtAuthenticationTokenConverter.class})
@TestPropertySource(
    properties = {
      "jwt.auth.converter.resource-id=simple-service",
      "jwt.auth.converter.principal-attribute=preferred_username"
    })
class SimpleServiceControllerTests {

  private static final String API_PUBLIC = "/api/public";
  private static final String API_PRIVATE = "/api/private";

  @Autowired private MockMvc mockMvc;

  @MockitoBean private JwtDecoder jwtDecoder;

  @Test
  void getPublicStringShouldReturnPublicMessage() throws Exception {
    mockMvc
        .perform(get(API_PUBLIC))
        .andExpect(status().isOk())
        .andExpect(content().string("It is public."));
  }

  @Test
  void getPrivateStringWithoutAuthenticationShouldReturn401() throws Exception {
    mockMvc.perform(get(API_PRIVATE)).andExpect(status().isUnauthorized());
  }

  @Test
  void getPrivateStringWithJwtWithoutUserRoleShouldReturn403() throws Exception {
    mockMvc.perform(get(API_PRIVATE).with(userJwtWithoutRole())).andExpect(status().isForbidden());
  }

  @Test
  void getPrivateStringWithJwtAndUserRoleShouldReturnPrivateMessage() throws Exception {
    mockMvc
        .perform(get(API_PRIVATE).with(userJwtWithUserRole()))
        .andExpect(status().isOk())
        .andExpect(content().string("ivan, it is private."));
  }

  private static JwtRequestPostProcessor userJwtWithoutRole() {
    return jwt().jwt(jwt -> jwt.subject("ivan"));
  }

  private static JwtRequestPostProcessor userJwtWithUserRole() {
    return jwt()
        .jwt(jwt -> jwt.subject("ivan"))
        .authorities(new SimpleGrantedAuthority("ROLE_USER"));
  }
}
