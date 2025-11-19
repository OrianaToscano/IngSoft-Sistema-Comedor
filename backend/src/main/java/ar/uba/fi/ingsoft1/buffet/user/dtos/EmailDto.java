package ar.uba.fi.ingsoft1.buffet.user.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailDto(
        @NotBlank @Email String email
) {
}
