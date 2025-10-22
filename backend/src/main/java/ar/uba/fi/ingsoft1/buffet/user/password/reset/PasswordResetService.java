package ar.uba.fi.ingsoft1.buffet.user.password.reset;

import ar.uba.fi.ingsoft1.buffet.user.User;
import ar.uba.fi.ingsoft1.buffet.user.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

@Service
public class PasswordResetService {

    private static final int RANDOM_BYTES_AMOUNT = 32;
    private static final String PASSWORD_RESET_URI = "recuperar-contraseña";

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;

    @Value("${FRONTEND_URL}")
    private String baseUrl;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            JavaMailSender mailSender,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
    }

    public void processResetRequest(String email) throws MessagingException {
        Optional<User> maybeUser = userRepository.findByEmail(email);
        if (maybeUser.isEmpty()) return;

        User user = maybeUser.get();
        String token = generateSecureToken();

        PasswordResetToken resetToken = new PasswordResetToken(token, user);

        passwordResetTokenRepository.save(resetToken);
        sendResetEmail(resetToken);
    }

    public boolean resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> maybeToken = passwordResetTokenRepository.findById(token);
        if (isInvalidPasswordResetToken(maybeToken)) return false;

        updatePasswordFromToken(maybeToken.get(), newPassword);

        return true;
    }

    private String generateSecureToken() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] randomBytes = new byte[RANDOM_BYTES_AMOUNT];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private void sendResetEmail(PasswordResetToken resetToken) throws MessagingException {
        String resetUrl = String.format("%s/%s?token=%s", baseUrl, PASSWORD_RESET_URI, resetToken.getToken());
        User user = resetToken.getUser();

        String emailBody = """
        <p>Hola %s,</p>
        <p>Recibimos una solicitud para restablecer tu contraseña. Si fuiste vos, hacé clic en el siguiente enlace para crear una nueva contraseña:
        <br><a href="%s">Restablecer contraseña</a></p>
        <p>Si el botón no funciona, también podés copiar y pegar este enlace en tu navegador:
        <br><a href="%s">%s</a></p>
        <p>Este enlace expirará en %d minutos por motivos de seguridad.
        <br>Si no solicitaste este cambio, podés ignorar este mensaje y tu contraseña seguirá siendo la misma.</p>
        <p>Saludos,<br>El equipo de Soporte</p>
        """.formatted(user.getUsername(), resetUrl, resetUrl, resetUrl, PasswordResetToken.EXPIRATION_TIME_MINUTES);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setTo(user.getEmail());
        helper.setSubject("Solicitud de Cambio de Contraseña");
        helper.setText(emailBody, true);

        mailSender.send(message);
    }

    public void deleteExpiredUnusedTokens() {
        passwordResetTokenRepository.deleteExpiredTokens(LocalDateTime.now());
    }

    private boolean isInvalidPasswordResetToken(Optional<PasswordResetToken> maybeToken) {
        return maybeToken.isEmpty() || !maybeToken.get().isValid();
    }

    private void updatePasswordFromToken(PasswordResetToken resetToken, String newPassword) {
        User user = resetToken.getUser();

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        passwordResetTokenRepository.delete(resetToken);
    }
}
