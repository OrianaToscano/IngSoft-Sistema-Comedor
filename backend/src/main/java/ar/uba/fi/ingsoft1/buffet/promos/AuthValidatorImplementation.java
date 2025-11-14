package ar.uba.fi.ingsoft1.buffet.promos;

import ar.uba.fi.ingsoft1.buffet.user.UserService;
import ar.uba.fi.ingsoft1.buffet.user.dtos.UserDTO;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthValidatorImplementation implements AuthValidator {

    private final UserService userService;

    public AuthValidatorImplementation(UserService userService) {
        this.userService = userService;
    }

    @Override
    public String getRole(String username) {

        Optional<UserDTO> maybeUser = userService.getUserByUsername(username);

        if (maybeUser.isEmpty()) {
            return null;
        }

        UserDTO user = maybeUser.get();

        return user.role();
    }
}
