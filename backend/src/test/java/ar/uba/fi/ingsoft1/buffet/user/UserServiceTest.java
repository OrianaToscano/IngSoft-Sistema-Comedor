package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.user.dtos.*;
import ar.uba.fi.ingsoft1.buffet.user.refresh_token.RefreshToken;
import ar.uba.fi.ingsoft1.buffet.user.refresh_token.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
    private static final Float TEST_CREDIT = 1000F;
    private static final String TEST_PHOTO_URL = "https://picsum.photos/200";

    @BeforeEach
    void setup() {
        var passwordEncoder = new BCryptPasswordEncoder();
        var passwordHash = passwordEncoder.encode(TEST_PASSWORD);

        UserRepository userRepository = mock();
        when(userRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());
        when(userRepository.findByUsername(TEST_USERNAME))
                .thenReturn(Optional.of(new User(TEST_USERNAME, passwordHash, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null)));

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
        UserCreateDTO dto = new UserCreateDTO(TEST_USERNAME+"_new", TEST_PASSWORD, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);

        Optional<TokenDTO> tokenDTO = userService.createUser(dto);
        assertTrue(tokenDTO.isPresent());
    }

    @Test
    void testCannotCreateAnAlreadyExistingUser() {
        UserCreateDTO dto = new UserCreateDTO(TEST_USERNAME, TEST_PASSWORD, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        userService.createUser(dto);

        Optional<TokenDTO> tokenDTO = userService.createUser(new UserCreateDTO(TEST_USERNAME, TEST_PASSWORD, "", "", "", 1, "", "", ""));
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

    @Test
    void testGetUsersFiltersOutAdmins() {
        UserRepository userRepository = mock(UserRepository.class);
        var users = List.of(
                new User("user1", "pass", "USER", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null),
                new User("admin1", "pass", "ADMIN", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null),
                new User("emp1", "pass", "EMPLOYEE", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null)
        );
        when(userRepository.findAll()).thenReturn(users);

        var service = new UserService(
                new JwtService("0".repeat(64), 1L),
                new BCryptPasswordEncoder(),
                userRepository,
                new RefreshTokenService(1L, 20, mock())
        );

        List<UserDTO> result = service.getUsers();

        assertEquals(2, result.size());
        assertTrue(result.stream().noneMatch(u -> u.role().equals("ADMIN")));
    }

    @Test
    void testUpdateRolePromotesUser() {
        User user = new User(TEST_USERNAME, "pass", "USER", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        var service = new UserService(
                new JwtService("0".repeat(64), 1L),
                new BCryptPasswordEncoder(),
                userRepository,
                new RefreshTokenService(1L, 20, mock())
        );

        UserDTO input = new UserDTO(TEST_USERNAME, "USER", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null, 0F);
        UserDTO updated = service.updateRole(input);

        assertEquals("EMPLOYEE", updated.role());
        assertEquals(TEST_USERNAME, updated.username());
        assertEquals(TEST_NAME, updated.name());
    }

    @Test
    void testUpdateRoleDemotesEmployee() {
        User user = new User(TEST_USERNAME, "pass", "EMPLOYEE", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        var service = new UserService(
                new JwtService("0".repeat(64), 1L),
                new BCryptPasswordEncoder(),
                userRepository,
                new RefreshTokenService(1L, 20, mock())
        );

        UserDTO input = new UserDTO(TEST_USERNAME, "EMPLOYEE", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null, 0F);
        UserDTO updated = service.updateRole(input);

        assertEquals("USER", updated.role());
        assertEquals(TEST_SURNAME, updated.surname());
    }

    @Test
    void testUpdateRoleThrowsForAdmin() {
        var service = new UserService(
                new JwtService("0".repeat(64), 1L),
                new BCryptPasswordEncoder(),
                mock(UserRepository.class),
                new RefreshTokenService(1L, 20, mock())
        );

        UserDTO input = new UserDTO(TEST_USERNAME, "ADMIN", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null, 0F);
        assertThrows(IllegalArgumentException.class, () -> service.updateRole(input));
    }

    @Test
    void testGetUserByUsernameUserExists() {
        Optional<UserDTO> result = userService.getUserByUsername(TEST_USERNAME);

        assertTrue(result.isPresent());
        UserDTO userDTO = result.get();
        assertEquals(TEST_USERNAME, userDTO.username());
        assertEquals(TEST_NAME, userDTO.name());
        assertEquals(TEST_SURNAME, userDTO.surname());
        assertEquals(TEST_EMAIL, userDTO.email());
        assertEquals(TEST_AGE, userDTO.age());
        assertEquals(TEST_GENDER, userDTO.gender());
        assertEquals(TEST_ADDRESS, userDTO.address());
    }

    @Test
    void testGetUserByUsernameUserDoesNotExist() {
        String nonExistentUsername = "nonexistentuser";

        Optional<UserDTO> result = userService.getUserByUsername(nonExistentUsername);

        assertTrue(result.isEmpty());
    }

    @Test
    void testUpdateCredit() {
        User user = new User(TEST_USERNAME, TEST_PASSWORD, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        Float userCredit = user.getCredit();
        Float addedCredit = TEST_CREDIT;

        UserCreditUpdateDTO userCreditUpdateDTO = new UserCreditUpdateDTO(addedCredit);
        Optional<UserDTO> updated = userService.updateCredit(user.getUsername(), userCreditUpdateDTO);
        assertTrue(updated.isPresent());

        UserDTO updatedUserDTO = updated.get();

        assertEquals(addedCredit + userCredit, updatedUserDTO.credit());
        assertNotEquals(addedCredit + userCredit, user.getCredit());
        assertNotEquals(userCredit, updatedUserDTO.credit());

        user.setCredit(addedCredit + userCredit);
        assertUserIsEqualToAnUserDTO(user, updatedUserDTO);
    }

    @Test
    void testUpdateCreditFailsIfCreditSmallerThanZero() {
        User user = new User(TEST_USERNAME, TEST_PASSWORD, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        Float userCredit = user.getCredit();
        Float addedCredit = -TEST_CREDIT;

        UserCreditUpdateDTO userCreditUpdateDTO = new UserCreditUpdateDTO(addedCredit);
        assertThrows(IllegalArgumentException.class, () -> userService.updateCredit(user.getUsername(), userCreditUpdateDTO));

        assertEquals(userCredit, user.getCredit());
    }

    @Test
    void testUpdatePhoto() {
        User user = new User(TEST_USERNAME, TEST_PASSWORD, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        String userPhotoUrl = user.getPhotoUrl();
        String newPhotoUrl = TEST_PHOTO_URL;

        UserPhotoUpdateDTO userPhotoUpdateDTO = new UserPhotoUpdateDTO(newPhotoUrl);
        Optional<UserDTO> updated = userService.updatePhoto(user.getUsername(), userPhotoUpdateDTO);
        assertTrue(updated.isPresent());

        UserDTO updatedUserDTO = updated.get();

        assertEquals(newPhotoUrl, updatedUserDTO.photoUrl());
        assertNotEquals(newPhotoUrl, user.getPhotoUrl());
        assertNotEquals(userPhotoUrl, updatedUserDTO.photoUrl());

        user.setPhotoUrl(newPhotoUrl);
        assertUserIsEqualToAnUserDTO(user, updatedUserDTO);
    }

    @Test
    void testRefresh() {
        RefreshTokenService mockRefreshTokenService = mock(RefreshTokenService.class);
        UserRepository mockUserRepository = mock(UserRepository.class);

        var service = new UserService(
                new JwtService("0".repeat(64), 1L),
                new BCryptPasswordEncoder(),
                mockUserRepository,
                mockRefreshTokenService
        );

        String testTokenValue = "valid_refresh_token";
        String newTestTokenValue = "new_generated_token";

        RefreshDTO refreshDTO = new RefreshDTO(testTokenValue);

        User mockUser = new User(TEST_USERNAME, TEST_PASSWORD, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);

        RefreshToken mockOldToken = mock(RefreshToken.class);
        when(mockOldToken.user()).thenReturn(mockUser);

        RefreshToken mockNewToken = mock(RefreshToken.class);
        when(mockNewToken.value()).thenReturn(newTestTokenValue);

        when(mockRefreshTokenService.findByValue(testTokenValue))
                .thenReturn(Optional.of(mockOldToken));

        when(mockRefreshTokenService.createFor(any(User.class)))
                .thenReturn(mockNewToken);

        Optional<TokenDTO> result = service.refresh(refreshDTO);

        assertTrue(result.isPresent());
        assertNotNull(result.get().accessToken());
        assertEquals(newTestTokenValue, result.get().refreshToken());
    }

    @Test
    void testCannotRefreshIfTokenNotFound() {
        RefreshTokenService mockRefreshTokenService = mock(RefreshTokenService.class);

        var service = new UserService(
                new JwtService("0".repeat(64), 1L),
                new BCryptPasswordEncoder(),
                mock(UserRepository.class),
                mockRefreshTokenService);

        String testTokenValue = "invalid_or_expired_token";
        RefreshDTO refreshDTO = new RefreshDTO(testTokenValue);

        when(mockRefreshTokenService.findByValue(testTokenValue)).thenReturn(Optional.empty());

        Optional<TokenDTO> result = service.refresh(refreshDTO);

        assertTrue(result.isEmpty());
    }

    private static void assertUserIsEqualToAnUserDTO(User user, UserDTO userDTO) {
        assertEquals(user.getUsername(), userDTO.username());
        assertEquals(user.getRole(), userDTO.role());
        assertEquals(user.getName(), userDTO.name());
        assertEquals(user.getSurname(), userDTO.surname());
        assertEquals(user.getEmail(), userDTO.email());
        assertEquals(user.getAge(), userDTO.age());
        assertEquals(user.getGender(), userDTO.gender());
        assertEquals(user.getAddress(), userDTO.address());
        assertEquals(user.getPhotoUrl(), userDTO.photoUrl());
        assertEquals(user.getCredit(), userDTO.credit());
    }
}