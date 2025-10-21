package ar.uba.fi.ingsoft1.buffet.user.password.reset;

import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequestDTO(
        @NotBlank String email
) {
}
