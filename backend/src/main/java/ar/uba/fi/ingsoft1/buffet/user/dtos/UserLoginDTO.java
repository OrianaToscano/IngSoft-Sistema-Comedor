package ar.uba.fi.ingsoft1.buffet.user.dtos;

import ar.uba.fi.ingsoft1.buffet.user.UserCredentials;
import jakarta.validation.constraints.NotBlank;

public record UserLoginDTO(
        @NotBlank String username,
        @NotBlank String password
) implements UserCredentials {
}
