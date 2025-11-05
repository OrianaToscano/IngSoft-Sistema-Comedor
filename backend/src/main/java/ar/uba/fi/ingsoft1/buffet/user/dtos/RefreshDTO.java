package ar.uba.fi.ingsoft1.buffet.user.dtos;

import jakarta.validation.constraints.NotBlank;

public record RefreshDTO(
        @NotBlank String refreshToken
) {
}
