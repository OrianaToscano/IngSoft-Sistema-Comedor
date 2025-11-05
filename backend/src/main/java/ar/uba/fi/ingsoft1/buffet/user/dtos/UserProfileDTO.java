package ar.uba.fi.ingsoft1.buffet.user.dtos;

import ar.uba.fi.ingsoft1.buffet.user.User;
import lombok.NonNull;

public record UserProfileDTO(
        @NonNull String name,
        @NonNull String surname,
        @NonNull Float credit,
        String photoUrl
) {
    public UserProfileDTO(User user) {
        this(user.getName(), user.getSurname(), user.getCredit(), user.getPhotoUrl());
    }
}
