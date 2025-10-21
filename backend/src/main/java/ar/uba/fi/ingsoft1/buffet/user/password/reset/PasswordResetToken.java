package ar.uba.fi.ingsoft1.buffet.user.password.reset;

import ar.uba.fi.ingsoft1.buffet.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetToken {

    protected static final int EXPIRATION_TIME_MINUTES = 30;

    @Id
    private String token;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDateTime expiresAt;

    public PasswordResetToken(String token, User user) {
        this.token = token;
        this.user = user;
        this.expiresAt = LocalDateTime.now().plusMinutes(EXPIRATION_TIME_MINUTES);
    }

    public boolean isValid() {
        return expiresAt.isAfter(LocalDateTime.now());
    }

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }
}
