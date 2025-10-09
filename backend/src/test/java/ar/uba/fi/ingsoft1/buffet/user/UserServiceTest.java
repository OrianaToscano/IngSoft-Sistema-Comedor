package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.user.refresh_token.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private UserService userService;

    private static final String TEST_USERNAME = "johnjohnson2004";
    private static final String TEST_PASSWORD = "1234";
    private static final String TEST_ROLE = "ROLE_USER";
    private static final String TEST_NAME = "john";
    private static final String TEST_SURNAME = "johnson";
    private static final String TEST_EMAIL = "john.johnson@gmail.com";
    private static final Integer TEST_AGE = 21;
    private static final String TEST_GENDER = "male";
    private static final String TEST_ADDRESS = "Av. Street 231";

    @BeforeEach
    void setup() {
        var passwordEncoder = new BCryptPasswordEncoder();
        var passwordHash = passwordEncoder.encode(TEST_PASSWORD);

        UserRepository userRepository = mock();
        when(userRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());
        when(userRepository.findByUsername(TEST_USERNAME))
                .thenReturn(Optional.of(new User(TEST_USERNAME, passwordHash, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS)));

        var key = "0".repeat(64);
        userService = new UserService(
                new JwtService(key, 1L),
                new BCryptPasswordEncoder(),
                userRepository,
                new RefreshTokenService(1L, 20, mock())
        );
    }

    @Test
    void loginUser() {
        var response = userService.loginUser(new UserLoginDTO(TEST_USERNAME, TEST_PASSWORD));
        assertNotNull(response.orElseThrow());
    }

    @Test
    void loginWithWrongPassword() {
        var response = userService.loginUser(new UserLoginDTO(TEST_USERNAME, TEST_PASSWORD + "_wrong"));
        assertEquals(Optional.empty(), response);
    }

    @Test
    void loginNonexistentUser() {
        var response = userService.loginUser(new UserLoginDTO(TEST_USERNAME + "_wrong", TEST_PASSWORD));
        assertEquals(Optional.empty(), response);
    }

    @Test
    void testCreateUser() {
        UserCreateDTO dto = new UserCreateDTO(TEST_USERNAME, TEST_PASSWORD, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS);

        Optional<TokenDTO> tokenDTO = userService.createUser(dto);
        assertTrue(tokenDTO.isPresent());
    }

    @Test
    void testCannotCreateAnAlreadyExistingUser() {
        UserCreateDTO dto = new UserCreateDTO(TEST_USERNAME, TEST_PASSWORD, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS);
        userService.createUser(dto);

        Optional<TokenDTO> tokenDTO = userService.createUser(new UserCreateDTO(TEST_USERNAME, TEST_PASSWORD, "", "", "", "", 1, "", ""));
        assertFalse(tokenDTO.isPresent());

        tokenDTO = userService.createUser(new UserCreateDTO("", TEST_PASSWORD, "", "", "", TEST_EMAIL, 1, "", ""));
        assertFalse(tokenDTO.isPresent());
    }

    @Test
    void testLoadUserByUsername() {
        UserDetails user = userService.loadUserByUsername(TEST_USERNAME);

        assertEquals(TEST_USERNAME, user.getUsername());
    }

    @Test
    void testLoadUserByUsernameThatDoesNotExist() {
        String otherUsername = "my_name_is_john";
        boolean isUsernameNotFound;

        try {
            userService.loadUserByUsername(otherUsername);
            isUsernameNotFound = false;
        } catch (UsernameNotFoundException e) {
            assertEquals("Username '%s' not found".formatted(otherUsername), e.getMessage());
            isUsernameNotFound = true;
        }

        assertTrue(isUsernameNotFound);
    }
}