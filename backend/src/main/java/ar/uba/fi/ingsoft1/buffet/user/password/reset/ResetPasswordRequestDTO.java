package ar.uba.fi.ingsoft1.buffet.user.password.reset;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequestDTO(
        @NotBlank @Email String email
) {
}
