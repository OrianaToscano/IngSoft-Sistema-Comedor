package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.user.dtos.UserCreateDTO;
import ar.uba.fi.ingsoft1.buffet.user.password.reset.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
        import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PasswordResetRestController.class)
@Import({SecurityConfig.class})
public class PasswordResetRestControllerTest {

    private static final String TEST_USERNAME = "johnjohnson2004";
    private static final String TEST_PASSWORD = "1234";
    private static final String TEST_NAME = "john";
    private static final String TEST_SURNAME = "johnson";
    private static final String TEST_EMAIL = "john.johnson@gmail.com";
    private static final Integer TEST_AGE = 21;
    private static final String TEST_GENDER = "male";
    private static final String TEST_ADDRESS = "Av. Street 231";
    private static final String VALID_TOKEN = "valid-token-123";
    private static final String INVALID_TOKEN = "invalid-token-456";
    private static final String NEW_PASSWORD = "newSecurePassword123";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private PasswordResetService passwordResetService;

    @MockitoBean
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        passwordResetTokenRepository.deleteAll();

        UserCreateDTO testUserDTO = new UserCreateDTO(
                TEST_USERNAME,
                TEST_PASSWORD,
                TEST_NAME,
                TEST_SURNAME,
                TEST_EMAIL,
                TEST_AGE,
                TEST_GENDER,
                TEST_ADDRESS,
                null
        );

        userService.createUser(testUserDTO);
    }

    @Test
    void testForgotPasswordOfExistingAccountWorks() throws Exception {
        String body = "{\"email\":\"%s\"}".formatted(TEST_EMAIL);

        mockMvc.perform(post("/password-resets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("If an account exists, a reset link has been sent."));
    }

    @Test
    void testForgotPasswordOfNonExistingAccountWorksButDoesNotCreateToken() throws Exception {
        String nonExistingEmail = "nonexistent@example.com";
        String body = "{\"email\":\"%s\"}".formatted(nonExistingEmail);


        List<PasswordResetToken> tokensBeforePost = passwordResetTokenRepository.findAll();
        assertEquals(0, tokensBeforePost.size());

        mockMvc.perform(post("/password-resets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("If an account exists, a reset link has been sent."));

        List<PasswordResetToken> tokensAfterPost = passwordResetTokenRepository.findAll();
        assertEquals(0, tokensAfterPost.size());
    }

    @Test
    void testForgotPasswordWithNonValidEmailIsBadRequest() throws Exception {
        String invalidEmail = "john.johnson--gmail/com";

        String body = "{\"email\":\"%s\"}".formatted(invalidEmail);

        mockMvc.perform(post("/password-resets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }


    @Test
    void testForgotPasswordIncorrectBodyParamsIsBadRequest() throws Exception {
        String invalidBody = "{\"anyKey\":\"%s\"}".formatted(TEST_EMAIL);

        mockMvc.perform(post("/password-resets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid arguments supplied: must not be blank"));
    }

    @Test
    void testResetPasswordWithValidTokenWorks() throws Exception {
        mockValidTokenResettingPassword();

        String body = String.format(
                "{\"token\": \"%s\", \"newPassword\": \"%s\"}",
                VALID_TOKEN, NEW_PASSWORD
        );

        mockMvc.perform(patch("/password-resets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Password updated successfully."));
    }

    @Test
    void testResetPasswordWithNonExistentOrExpiredTokenIsBadRequest() throws Exception {
        mockInvalidTokenResettingPassword();

        String body = String.format(
                        "{\"token\": \"%s\", \"newPassword\": \"%s\"}",
                        INVALID_TOKEN, NEW_PASSWORD
        );

        mockMvc.perform(patch("/password-resets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid or expired token."));
    }

    @Test
    void testResetPasswordWithMissingTokenIsBadRequest() throws Exception {
        String invalidBody = "{\"newPassword\": \"anyPassword123\"}";

        mockMvc.perform(patch("/password-resets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    private void mockValidTokenResettingPassword() {
        when(passwordResetService.resetPassword(VALID_TOKEN, NEW_PASSWORD))
                .thenReturn(true);
    }

    private void mockInvalidTokenResettingPassword() {
        when(passwordResetService.resetPassword(INVALID_TOKEN, NEW_PASSWORD))
                .thenReturn(false);
    }
}
