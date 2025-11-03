package ar.uba.fi.ingsoft1.buffet.orders.dtos;

import ar.uba.fi.ingsoft1.buffet.user.User;
import lombok.NonNull;

public record OrderUserDTO(
        @NonNull String username,
        @NonNull String name,
        @NonNull String surname
) {
    public OrderUserDTO(User user) {
        this(user.getUsername(), user.getName(), user.getSurname());
    }
}
