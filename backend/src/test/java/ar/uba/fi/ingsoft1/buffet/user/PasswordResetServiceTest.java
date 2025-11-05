package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.user.password.reset.PasswordResetService;
import ar.uba.fi.ingsoft1.buffet.user.password.reset.PasswordResetToken;
import ar.uba.fi.ingsoft1.buffet.user.password.reset.PasswordResetTokenRepository;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class PasswordResetServiceTest {

    private static final String TEST_USERNAME = "johnjohnson2004";
    private static final String TEST_PASSWORD = "1234";
    private static final String TEST_ROLE = "ROLE_USER";
    private static final String TEST_NAME = "john";
    private static final String TEST_SURNAME = "johnson";
    private static final String TEST_EMAIL = "john.johnson@gmail.com";
    private static final Integer TEST_AGE = 21;
    private static final String TEST_GENDER = "male";
    private static final String TEST_ADDRESS = "Av. Street 231";
    private static final String VALID_TOKEN = "valid-token-123";
    private static final String INVALID_TOKEN = "invalid-token-456";
    private static final String NEW_PASSWORD = "newSecurePassword123";

    private static final String BASE_URL = "http://localhost:3000";

    private PasswordResetService passwordResetService;

    private UserRepository userRepository;
    private PasswordResetTokenRepository passwordResetTokenRepository;
    private JavaMailSender mailSender;
    private PasswordEncoder passwordEncoder;

    private User testUser;

    private PasswordResetToken validToken;

    @BeforeEach
    void setUp() {

        passwordEncoder = new BCryptPasswordEncoder();
        testUser = new User(TEST_USERNAME, passwordEncoder.encode(TEST_PASSWORD), TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        mockDependencies();

        passwordResetService = new PasswordResetService(
                userRepository,
                passwordResetTokenRepository,
                mailSender,
                passwordEncoder
        );

        setBaseUrl();
    }

    @Test
    void testProcessResetRequestExistingUser() throws Exception {
        passwordResetService.processResetRequest(TEST_EMAIL);
        verify(userRepository).findByEmail(TEST_EMAIL);
        verify(passwordResetTokenRepository).save(any(PasswordResetToken.class));
        verify(mailSender).createMimeMessage();
    }

    @Test
    void testProcessResetRequestNonExistingUser() throws Exception {
        String nonExistingEmail = "nonexistent@example.com";

        passwordResetService.processResetRequest(nonExistingEmail);
        verify(userRepository).findByEmail(nonExistingEmail);
        verify(passwordResetTokenRepository, never()).save(any(PasswordResetToken.class));
        verify(mailSender, never()).createMimeMessage();
    }

    @Test
    void testProcessResetRequestWithInvalidEmail() throws Exception {
        String invalidEmail = "//@@Invalid-e@xample.com´´+";

        passwordResetService.processResetRequest(invalidEmail);
        verify(userRepository).findByEmail(invalidEmail);
        verify(passwordResetTokenRepository, never()).save(any(PasswordResetToken.class));
        verify(mailSender, never()).createMimeMessage();
    }

    @Test
    void testResetPasswordWithValidToken() {
        assertTrue(passwordResetService.resetPassword(VALID_TOKEN, NEW_PASSWORD));
        verify(passwordResetTokenRepository).findById(VALID_TOKEN);
        verify(userRepository).save(testUser);
        verify(passwordResetTokenRepository).delete(validToken);
    }

    @Test
    void testResetPasswordWithInvalidToken() {
        assertFalse(passwordResetService.resetPassword(INVALID_TOKEN, NEW_PASSWORD));
        verify(passwordResetTokenRepository).findById(INVALID_TOKEN);
        verify(userRepository, never()).save(testUser);
        verify(passwordResetTokenRepository, never()).delete(validToken);
    }

    private void mockDependencies() {
        userRepository = mock(UserRepository.class);
        passwordResetTokenRepository = mock(PasswordResetTokenRepository.class);
        mailSender = mock(JavaMailSender.class);
        validToken = mock(PasswordResetToken.class);

        mockMainBehaviour();
    }

    private void mockMainBehaviour() {
        mockMailSenderBehaviour();
        mockUserRepositoryBehaviour();
        mockPasswordResetTokenRepositoryBehaviour();
    }

    private void mockUserRepositoryBehaviour() {
        when(userRepository.findByEmail(anyString())).thenAnswer(invocation -> {
            String email = invocation.getArgument(0);

            if (email.equals(TEST_EMAIL)) {
                return Optional.of(testUser);
            }
            return Optional.empty();
        });

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private void mockPasswordResetTokenRepositoryBehaviour() {
        Optional<PasswordResetToken> maybeValidToken = mock(Optional.class);
        Optional<PasswordResetToken> maybeInvalidToken = mock(Optional.class);

        when(maybeValidToken.get()).thenReturn(validToken);
        when(maybeValidToken.isEmpty()).thenReturn(false);

        when(validToken.isValid()).thenReturn(true);
        when(validToken.getUser()).thenReturn(testUser);

        when(maybeInvalidToken.isEmpty()).thenReturn(true);

        when(passwordResetTokenRepository.findById(anyString())).thenAnswer(invocation -> {
            String token = invocation.getArgument(0);

            if (token.equals(VALID_TOKEN)) {
                return maybeValidToken;
            }
            return maybeInvalidToken;
        });

    }

    private void mockMailSenderBehaviour() {
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    private void setBaseUrl() {
        try {
            var field = passwordResetService.getClass().getDeclaredField("baseUrl");
            field.setAccessible(true);
            field.set(passwordResetService, BASE_URL);
        } catch (Exception e) {
            throw new RuntimeException("Error setting baseUrl field", e);
        }
    }

}