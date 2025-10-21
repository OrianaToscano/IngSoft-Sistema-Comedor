package ar.uba.fi.ingsoft1.buffet.user.password.reset;

import lombok.NonNull;

public record ResetPasswordDetailsDTO(
        @NonNull String token,
        @NonNull String newPassword
) {
}
