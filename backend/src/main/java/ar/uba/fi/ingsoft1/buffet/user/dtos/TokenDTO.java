package ar.uba.fi.ingsoft1.buffet.user.dtos;

import jakarta.validation.constraints.NotNull;

public record TokenDTO(
        @NotNull String accessToken,
        String refreshToken
) {
}
