package cybertel.fieldproject.backend.controllers;

import cybertel.fieldproject.backend.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.*;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@DisplayName("UserController – /users/me")
class UserControllerTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private UserService userService; // not used by /users/me, but required by context

    @Test
    @DisplayName("Authenticated: returns username/email from JWT; first/last are null")
    void me_ok() throws Exception {
        mvc.perform(get("/users/me")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .jwt(jwt -> jwt
                                        .claim("sub", "kc-1")
                                        .claim("preferred_username", "mat")
                                        .claim("email", "m@cyber.tel"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.username", is("mat")))
                .andExpect(jsonPath("$.email", is("m@cyber.tel")))
                .andExpect(jsonPath("$.firstName").doesNotExist())
                .andExpect(jsonPath("$.lastName").doesNotExist());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("Unauthenticated: 401")
    void me_unauthenticated() throws Exception {
        mvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());
    }
}