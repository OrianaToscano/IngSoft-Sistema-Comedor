package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.user.dtos.RefreshDTO;
import ar.uba.fi.ingsoft1.buffet.user.dtos.TokenDTO;
import ar.uba.fi.ingsoft1.buffet.user.dtos.UserLoginDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SessionRestController.class)
@Import({SecurityConfig.class})
public class SessionRestControllerTest {

    private static final String TEST_USERNAME = "johnjohnson2004";
    private static final String TEST_PASSWORD = "1234";

    private static final String mockedAccesKey = "my_super_secret_access_key";
    private static final String mockedRefreshToken = "an_incredible_refresh_token";
    private static final String mockedNewAccesKey = "a_new_super_secret_access_key";
    private static final String mockedNewRefreshToken = "a_new_revalidated_refresh_token";


    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserService userService;

    @BeforeEach
    void mockServices() {
        when(userService.loginUser(any(UserLoginDTO.class)))
                .thenReturn(Optional.empty());

        when(userService.loginUser(new UserLoginDTO(TEST_USERNAME, TEST_PASSWORD)))
                .thenReturn(Optional.of(new TokenDTO(mockedAccesKey, mockedRefreshToken)));

        when(userService.refresh(new RefreshDTO(mockedRefreshToken)))
                .thenReturn(Optional.of(new TokenDTO(mockedNewAccesKey, mockedNewRefreshToken)));
    }

    @Test
    void testLogin() throws Exception {
        String body = """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted(TEST_USERNAME, TEST_PASSWORD);

        mockMvc.perform(post("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value(mockedAccesKey))
                .andExpect(jsonPath("$.refreshToken").value(mockedRefreshToken))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Session created successfully. User can log in"));
    }

    @Test
    void testNonexistentUserLogIn() throws Exception {
        String body = """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted("an unknown username", "1234 let me in");

        mockMvc.perform(post("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password supplied"))
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testWrongPassword() throws Exception {
        String body = """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted(TEST_USERNAME, "this is not my password");

        mockMvc.perform(post("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password supplied"))
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testLogInBadRequest() throws Exception {
        String body = """
                {
                    "name": "%s",
                    "surname": "%s",
                    "password": "%s"
                }
                """.formatted("john", "johnson", TEST_PASSWORD);

        mockMvc.perform(post("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid arguments supplied: must not be blank"))
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testRefreshSession() throws Exception {
        String body = """
                {
                    "refreshToken": "%s"
                }
                """.formatted(mockedRefreshToken);

        mockMvc.perform(put("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value(mockedNewAccesKey))
                .andExpect(jsonPath("$.refreshToken").value(mockedNewRefreshToken))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Session refreshed"));
    }

    @Test
    void testRefreshSessionWithInvalidRefreshToken() throws Exception {
        String body = """
                {
                    "refreshToken": "%s"
                }
                """.formatted("this_is_not_a_stored_refresh_token");

        mockMvc.perform(put("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid refresh token supplied"));
    }

    @Test
    void testRefreshSessionBadRequest() throws Exception {
        String body = """
                {
                    "accessToken": "%s"
                }
                """.formatted("ther_should_not_be_an_access_token_here");

        mockMvc.perform(put("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid arguments supplied: must not be blank"));
    }
}
