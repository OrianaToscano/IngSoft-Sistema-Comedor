package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class UserRepositoryTest {

    private static final String TEST_USERNAME = "johnjohnson2004";
    private static final String TEST_PASSWORD = "1234";
    private static final String TEST_ROLE = "ROLE_USER";
    private static final String TEST_NAME = "john";
    private static final String TEST_SURNAME = "johnson";
    private static final String TEST_EMAIL = "john.johnson@gmail.com";
    private static final Integer TEST_AGE = 21;
    private static final String TEST_GENDER = "male";
    private static final String TEST_ADDRESS = "Av. Street 231";

    @Autowired
    private UserRepository userRepository;

    @Test
    void testSaveNewUser() {
        saveUser();
        Optional<User> found = userRepository.findByUsername(TEST_USERNAME);

        assertTrue(found.isPresent());
    }

    @Test
    void testCheckIfUserWasSavedCorrectly() {
        saveUser();
        Optional<User> found = userRepository.findByUsername(TEST_USERNAME);

        assertTrue(found.isPresent());

        User user = found.get();
        assertEquals(TEST_USERNAME, user.getUsername());
        assertEquals(TEST_PASSWORD, user.getPassword());
        assertEquals(TEST_ROLE, user.getRole());
        assertEquals(TEST_NAME, user.getName());
        assertEquals(TEST_SURNAME, user.getSurname());
        assertEquals(TEST_EMAIL, user.getEmail());
        assertEquals(TEST_AGE, user.getAge());
        assertEquals(TEST_GENDER, user.getGender());
        assertEquals(TEST_ADDRESS, user.getAddress());
    }

    @Test
    void testCannotFindAUserThatDoesNotExist() {
        Optional<User> found = userRepository.findByUsername(TEST_USERNAME);

        assertFalse(found.isPresent());
    }

    @Test
    void testEachUserReturnsItsOwnInformation() {
        saveUser();
        String username = "some username";
        String password = "some password";
        String role = "ROLE_ADMIN";
        String name = "some name";
        String surname = "some surname";
        String email = "some email";
        Integer age = 5;
        String gender = "some gender";
        String address = "some address";
        userRepository.save(new User(username, password, role, name, surname, email, age, gender, address, null));

        Optional<User> foundUser = userRepository.findByUsername(TEST_USERNAME);
        Optional<User> foundOtherUser = userRepository.findByUsername(username);

        assertTrue(foundUser.isPresent());
        assertTrue(foundOtherUser.isPresent());

        User user = foundUser.get();
        User otherUser = foundOtherUser.get();

        assertNotEquals(user.getUsername(), otherUser.getUsername());
        assertNotEquals(user.getPassword(), otherUser.getPassword());
        assertNotEquals(user.getRole(), otherUser.getRole());
        assertNotEquals(user.getName(), otherUser.getName());
        assertNotEquals(user.getSurname(), otherUser.getSurname());
        assertNotEquals(user.getEmail(), otherUser.getEmail());
        assertNotEquals(user.getAge(), otherUser.getAge());
        assertNotEquals(user.getGender(), otherUser.getGender());
        assertNotEquals(user.getAddress(), otherUser.getAddress());
    }

    private void saveUser() {
        User user = new User(TEST_USERNAME, TEST_PASSWORD, TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS, null);
        userRepository.save(user);
    }
}
