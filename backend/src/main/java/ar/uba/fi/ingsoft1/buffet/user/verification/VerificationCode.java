package ar.uba.fi.ingsoft1.buffet.user.verification;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
public class VerificationCode {

    private static final String CODE_FORMAT = "%06d";
    private static final int MAX_INCLUDED_CODE = 999999;
    protected static final int EXPIRATION_TIME_MINUTES = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false, length = 6)
    private String code;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean used;

    public VerificationCode(String email, String code) {
        this.email = email;
        this.code = code;
        this.expiresAt = LocalDateTime.now().plusMinutes(EXPIRATION_TIME_MINUTES);
        this.used = false;
    }

    public boolean isValid() {
        return !this.used && this.expiresAt.isAfter(LocalDateTime.now());
    }

    public void deactivate() {
        this.used = false;
    }

    public static String generateCode() {
        return String.format(CODE_FORMAT, new SecureRandom().nextInt(MAX_INCLUDED_CODE + 1));
    }
}
