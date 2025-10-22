package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.config.security.JwtService;
import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.hamcrest.Matchers.containsInAnyOrder;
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

    private static final String mockedAccesKey = "my_super_secret_access_key";
    private static final String mockedRefreshToken = "an_incredible_refresh_token";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserService userService;

    @BeforeEach
    void mockServices() {
        when(userService.createUser(makeUserCreateDTO()))
                .thenReturn(Optional.of(new TokenDTO(mockedAccesKey, mockedRefreshToken)));
    }

    @Test
    void testRegisterUser() throws Exception {
        String body = generatePostUserBody();

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value(mockedAccesKey))
                .andExpect(jsonPath("$.refreshToken").value(mockedRefreshToken))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User created successfully."));

    }

    @Test
    void testRegisterUserThatExists() throws Exception {
        String body = generatePostUserBody();

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("User already exists."))
                .andExpect(jsonPath("$.invalid").isArray())
                .andExpect(jsonPath("$.invalid").value(containsInAnyOrder("username", "email")));
    }

    @Test
    void testRegisterUserBadRequest() throws Exception {
        String invalidBody = """
                {
                    "username": "Pablo",
                    "password": "pablocontraseña"
                }
                """;

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid body fields or values"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"}, username = "ADMIN")
    void testGetUsers() throws Exception {
        String body = generatePostUserBody();

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());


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
        String body = generatePostUserBody();

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/users/"+TEST_USERNAME)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User created successfully."));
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
        return new UserCreateDTO(TEST_USERNAME, TEST_PASSWORD, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS);
    }
}
