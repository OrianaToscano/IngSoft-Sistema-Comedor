package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/users")
@Tag(name = "1 - Users")
class UserRestController {
    private final UserService userService;

    @Autowired
    UserRestController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Create a new user")
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "409", description = "User already exists", content = @Content)
    ResponseEntity<TokenDTO> signUp(
            @Valid @NonNull @RequestBody UserCreateDTO data
    ) throws MethodArgumentNotValidException {
        return userService.createUser(data)
                .map(tk -> ResponseEntity.status(HttpStatus.CREATED).body(tk))
                .orElse(ResponseEntity.status(HttpStatus.CONFLICT).build());
    }

    @GetMapping
    public ResponseEntity<JsonResponse> listUsers() {
        List<UserDTO> userDTOS = userService.getUsers();

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(userDTOS);
        return ResponseEntity.ok().body(response);
    }

    @PatchMapping("/{username}")
    public ResponseEntity<JsonResponse> promoteUser(
            @PathVariable String username
    ) {
        /*
         * TODO
         * conseguir el usuario -> Error si username invalida
         * ver si el rol del usuario es uno -> service.promote(username) o (userDTO) todavía no lo decido
         * y si es el otro rol service.demote
         * */
        return ResponseEntity.ok().body(new JsonResponse());
    }
}
