package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.DTOs.UserDTO;
import cybertel.fieldproject.backend.config.SecurityTestConfig;
import cybertel.fieldproject.backend.exception.UserAuthenticationException;
import cybertel.fieldproject.backend.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FarmController.class)
@Import(SecurityTestConfig.class)
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    @DisplayName("/users/me delegates to service and returns payload from DTO")
    void getAuthenticatedUserDelegatesToService() throws Exception {
        UserDTO dto = new UserDTO("user@example.com", "username", "First", "Last");
        when(userService.syncAuthenticatedUser(any(Jwt.class))).thenReturn(dto);

        mockMvc.perform(get("/users/me")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt.claim("sub", "kc-1")
                                        .claim("preferred_username", "username")
                                        .claim("email", "user@example.com"))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.username").value("username"))
                .andExpect(jsonPath("$.firstName").value("First"))
                .andExpect(jsonPath("$.lastName").value("Last"));

        ArgumentCaptor<Jwt> jwtCaptor = ArgumentCaptor.forClass(Jwt.class);
        verify(userService).syncAuthenticatedUser(jwtCaptor.capture());
        assertThat(jwtCaptor.getValue().getSubject()).isEqualTo("kc-1");
    }

    @Test
    @DisplayName("/users/me propagates authentication errors as 500 by default")
    void getAuthenticatedUserMapsExceptions() throws Exception {
        when(userService.syncAuthenticatedUser(any(Jwt.class)))
                .thenThrow(new UserAuthenticationException("bad token"));

        mockMvc.perform(get("/users/me")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt.claim("sub", "kc-1"))))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("/users/me/details returns JWT-derived information without hitting service")
    void getUserInfoReadsJwt() throws Exception {
        mockMvc.perform(get("/users/me/details")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt.claim("sub", "kc-1")
                                        .claim("preferred_username", "username")
                                        .claim("email", "user@example.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("username"))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.firstName").doesNotExist())
                .andExpect(jsonPath("$.lastName").doesNotExist());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("unauthenticated requests are rejected with 401")
    void unauthenticatedRequests() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());
    }
}