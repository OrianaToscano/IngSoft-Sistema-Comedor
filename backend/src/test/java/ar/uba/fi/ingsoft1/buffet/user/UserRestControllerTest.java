package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.common.mail.EmailService;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.user.dtos.*;
import ar.uba.fi.ingsoft1.buffet.user.verification.VerificationCodeService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserRestController.class)
@Import({SecurityConfig.class})
public class UserRestControllerTest {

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

    private static final String mockedAccessKey = "my_super_secret_access_key";
    private static final String mockedRefreshToken = "an_incredible_refresh_token";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private VerificationCodeService verificationCodeService;

    @MockitoBean
    private EmailService emailService;

    void mockServices() {
        when(userService.createUser(makeUserCreateDTO()))
                .thenReturn(Optional.of(new TokenDTO(mockedAccessKey, mockedRefreshToken)));
    }

    @Test
    void testRegisterUser() throws Exception {
        mockServices();
        String body = generatePostUserBody();

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value(mockedAccessKey))
                .andExpect(jsonPath("$.refreshToken").value(mockedRefreshToken))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User created successfully"));

    }

    @Test
    void testRegisterUserThatExists() throws Exception {
        String body = generatePostUserBody();

        when(userService.createUser(makeUserCreateDTO()))
                .thenReturn(Optional.of(new TokenDTO(mockedAccessKey, mockedRefreshToken)))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("User already exists"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"}, username = "ADMIN")
    void testGetUsers() throws Exception {
        mockServices();
        mockGetUsers();

        mockMvc.perform(get("/users")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.results").isArray())
                .andExpect(jsonPath("$.results[0].username").value(TEST_USERNAME))
                .andExpect(jsonPath("$.results[0].name").value(TEST_NAME))
                .andExpect(jsonPath("$.results[0].surname").value(TEST_SURNAME))
                .andExpect(jsonPath("$.results[0].email").value(TEST_EMAIL))
                .andExpect(jsonPath("$.results[0].age").value(TEST_AGE))
                .andExpect(jsonPath("$.results[0].gender").value(TEST_GENDER))
                .andExpect(jsonPath("$.results[0].address").value(TEST_ADDRESS));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanPromoteUser() throws Exception {
        mockServices();

        UserDTO userToPromote = new UserDTO(TEST_USERNAME, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null, 0F);
        UserDTO promotedUser = new UserDTO(TEST_USERNAME, "ROLE_EMPLOYEE", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null, 0F);

        when(userService.getUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(userToPromote));
        when(userService.updateRole(userToPromote)).thenReturn(promotedUser);

        mockMvc.perform(patch("/users/"+TEST_USERNAME)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.results.username").value(TEST_USERNAME))
                .andExpect(jsonPath("$.results.role").value("ROLE_EMPLOYEE"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCanDemoteEmployee() throws Exception {
        mockServices();

        UserDTO userToDemote = new UserDTO(TEST_USERNAME, "ROLE_EMPLOYEE", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null, 0F);
        UserDTO demotedUser = new UserDTO(TEST_USERNAME, "ROLE_USER", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null, 0F);

        when(userService.getUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(userToDemote));
        when(userService.updateRole(userToDemote)).thenReturn(demotedUser);

        mockMvc.perform(patch("/users/"+TEST_USERNAME)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.results.username").value(TEST_USERNAME))
                .andExpect(jsonPath("$.results.role").value("ROLE_USER"));

    }


    @Test
    @WithMockUser(roles = {"ADMIN"})
    void testAdminCannotChangeAdminRole() throws Exception {
        UserDTO adminUser = new UserDTO(TEST_USERNAME, "ROLE_ADMIN", TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null, 0F);

        when(userService.getUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(adminUser));

        // Mock para que updateRole lance la excepción
        when(userService.updateRole(adminUser))
                .thenThrow(new IllegalArgumentException());

        mockMvc.perform(patch("/users/"+TEST_USERNAME)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Cannot demote neither promote user"));

    }

    @Test
    void testGetProfileData() throws Exception {
        jwtSetUpUser();

        when(userService.getUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(makeUserDTO()));

        mockMvc.perform(get("/users/profile")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.results.name").value(TEST_NAME))
                .andExpect(jsonPath("$.results.surname").value(TEST_SURNAME))
                .andExpect(jsonPath("$.results.credit").value(TEST_CREDIT))
                .andExpect(jsonPath("$.results.photoUrl").value(TEST_PHOTO_URL));
    }

    @Test
    void testUpdateUserCredit() throws Exception {
        jwtSetUpUser();

        String requestBody = """
            {
                "addedCredit": %f
            }
            """.formatted(TEST_CREDIT);

        when(userService.updateCredit(eq(TEST_USERNAME), any(UserCreditUpdateDTO.class)))
                .thenReturn(Optional.of(makeUserDTO()));

        mockMvc.perform(patch("/users/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User credit updated successfully"));
    }

    @Test
    void testCannotUpdateUserCreditIfUserNotFound() throws Exception {
        jwtSetUpUser();

        String requestBody = """
            {
                "addedCredit": %f
            }
            """.formatted(TEST_CREDIT);

        when(userService.updateCredit(eq(TEST_USERNAME), any(UserCreditUpdateDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(patch("/users/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void testCannotUpdateUserCreditIfCreditSmallerThanZero() throws Exception {
        jwtSetUpUser();

        String requestBody = """
            {
                "addedCredit": %f
            }
            """.formatted(-TEST_CREDIT);

        when(userService.updateCredit(eq(TEST_USERNAME), any(UserCreditUpdateDTO.class)))
                .thenThrow(new IllegalArgumentException("Price must be equal or greater than zero."));

        mockMvc.perform(patch("/users/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Price must be equal or greater than zero."));
    }

    @Test
    void testUpdateUserPhoto() throws Exception {
        jwtSetUpUser();

        String requestBody = """
            {
                "newUrl": "%s"
            }
            """.formatted(TEST_PHOTO_URL);

        when(userService.updatePhoto(eq(TEST_USERNAME), any(UserPhotoUpdateDTO.class)))
                .thenReturn(Optional.of(makeUserDTO()));

        mockMvc.perform(patch("/users/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User photo updated successfully"));
    }

    @Test
    void testCannotUpdateUserPhotoIfUserNotFound() throws Exception {
        jwtSetUpUser();

        String requestBody = """
            {
                "newUrl": "%s"
            }
            """.formatted(TEST_PHOTO_URL);

        when(userService.updatePhoto(eq(TEST_USERNAME), any(UserPhotoUpdateDTO.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(patch("/users/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    private String generatePostUserBody() {
        return """
                {
                    "username": "%s",
                    "password": "%s",
                    "name": "%s",
                    "surname": "%s",
                    "email": "%s",
                    "age": %d,
                    "gender": "%s",
                    "address": "%s"
                }
                """.formatted(TEST_USERNAME, TEST_PASSWORD, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS);
    }

    private UserCreateDTO makeUserCreateDTO() {
        return new UserCreateDTO(TEST_USERNAME, TEST_PASSWORD, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
    }


    private void mockGetUsers() {
        UserDTO userDTO = new UserDTO(TEST_USERNAME, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null, 0F);
        List<UserDTO> mockUsers = List.of(userDTO);

        when(userService.getUsers()).thenReturn(mockUsers);
    }

    private UserDTO makeUserDTO() {
        return new UserDTO(TEST_USERNAME, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, TEST_PHOTO_URL, TEST_CREDIT);
    }

    private void jwtSetUpUser() {
        JwtUserDetails principal = Mockito.mock(JwtUserDetails.class);

        Mockito.when(principal.username()).thenReturn(TEST_USERNAME);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority(TEST_ROLE))
        );

        SecurityContextHolder.getContext().setAuthentication(auth);
    }

}
