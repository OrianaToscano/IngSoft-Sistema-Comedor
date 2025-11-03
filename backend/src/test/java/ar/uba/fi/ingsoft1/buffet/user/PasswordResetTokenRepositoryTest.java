package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.user.password.reset.PasswordResetToken;
import ar.uba.fi.ingsoft1.buffet.user.password.reset.PasswordResetTokenRepository;
import net.bytebuddy.asm.Advice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DataJpaTest
public class PasswordResetTokenRepositoryTest {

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
    private static final String ANOTHER_TOKEN = "another_valid_token_456";
    private static final String NON_EXISTING_TOKEN = "non_existing_token";

    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private UserRepository userRepository;

    private User testUser1;
    private User testUser2;
    private PasswordResetToken validToken;
    private PasswordResetToken expiredToken;
    private PasswordResetToken anotherValidToken;

    @BeforeEach
    void setUp() {
        testEntityManager.clear();

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        testUser1 = new User(TEST_USERNAME, passwordEncoder.encode(TEST_PASSWORD), TEST_ROLE, TEST_NAME, TEST_SURNAME, TEST_EMAIL, TEST_AGE, TEST_GENDER, TEST_ADDRESS);
        testUser2 = new User(TEST_USERNAME + "2", passwordEncoder.encode(TEST_PASSWORD + "2"), TEST_ROLE,TEST_NAME + "2",TEST_SURNAME + "2","2" + TEST_EMAIL,TEST_AGE + 5,"female",TEST_ADDRESS + " 2");

        userRepository.save(testUser1);
        userRepository.save(testUser2);

    }

    private void finishSetUpAndSaveTokens() {
        validToken = new PasswordResetToken(VALID_TOKEN, testUser1);
        anotherValidToken = new PasswordResetToken(ANOTHER_TOKEN, testUser2);
        passwordResetTokenRepository.save(validToken);
        passwordResetTokenRepository.save(anotherValidToken);
    }

    @Test
    void testSaveToken() {
        validToken = new PasswordResetToken(VALID_TOKEN, testUser1);
        PasswordResetToken saved = passwordResetTokenRepository.save(validToken);

        findTokenAndCheckIfItWasSavedCorrectly(saved, testUser1);
    }

    @Test
    void testFindByIdExistingToken() {
        finishSetUpAndSaveTokens();

        Optional<PasswordResetToken> found = passwordResetTokenRepository.findById(validToken.getToken());

        assertTrue(found.isPresent());
        assertEquals(validToken.getToken(), found.get().getToken());
        assertEquals(testUser1.getUsername(), found.get().getUser().getUsername());
    }

    @Test
    void testFindByIdNonExistingToken() {
        finishSetUpAndSaveTokens();

        searchForNonExistingTokenAndCheckItDoesNotExists(NON_EXISTING_TOKEN);
    }

    @Test
    void testDeleteTokenWorks() {
        finishSetUpAndSaveTokens();

        findTokenAndCheckIfItWasSavedCorrectly(validToken, testUser1);

        passwordResetTokenRepository.delete(validToken);

        searchForNonExistingTokenAndCheckItDoesNotExists(validToken.getToken());
    }

    private void findTokenAndCheckIfItWasSavedCorrectly(PasswordResetToken token, User expectedUser) {
        assertNotNull(token);

        Optional<PasswordResetToken> found = passwordResetTokenRepository.findById(token.getToken());

        assertNotNull(found);
        assertTrue(found.isPresent());
        assertTrue(found.get().isValid());
        assertEquals(token.getToken(), found.get().getToken());
        assertEquals(expectedUser.getUsername(), found.get().getUser().getUsername());
    }

    private void searchForNonExistingTokenAndCheckItDoesNotExists(String token) {
        Optional<PasswordResetToken> found = passwordResetTokenRepository.findById(token);

        assertNotNull(found);
        assertTrue(found.isEmpty());
    }
}
