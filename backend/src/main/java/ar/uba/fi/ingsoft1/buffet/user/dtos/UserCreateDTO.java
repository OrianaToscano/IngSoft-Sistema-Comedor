package ar.uba.fi.ingsoft1.buffet.user.dtos;

import ar.uba.fi.ingsoft1.buffet.config.security.SecurityConfig;
import ar.uba.fi.ingsoft1.buffet.user.User;
import ar.uba.fi.ingsoft1.buffet.user.UserCredentials;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.function.Function;

public record UserCreateDTO(
        String code,
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String name,
        @NotBlank String surname,
        @NotBlank @Email String email,
        @NotNull @Min(0) Integer age,
        @NotBlank String gender,
        @NotBlank String address,
        String photoUrl

) implements UserCredentials {
    public User asUser(Function<String, String> encryptPassword) {
        return new User(username, encryptPassword.apply(password), SecurityConfig.USER_ROLE, name, surname, email, age, gender, address, photoUrl);
    }

    public UserCreateDTO(String username, String password, String name, String surname, String email, Integer age, String gender, String address, String photoUrl) {
        this(null, username, password, name, surname, email, age, gender, address, photoUrl);
    }
}
