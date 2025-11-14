package ar.uba.fi.ingsoft1.buffet.user;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import ar.uba.fi.ingsoft1.buffet.common.mail.EmailService;
import ar.uba.fi.ingsoft1.buffet.common.mail.MailContent;
import ar.uba.fi.ingsoft1.buffet.config.security.JwtUserDetails;
import ar.uba.fi.ingsoft1.buffet.user.dtos.*;
import ar.uba.fi.ingsoft1.buffet.user.verification.VerificationCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@Tag(name = "1 - Users")
class UserRestController {
    private final UserService userService;
    private final VerificationCodeService verificationCodeService;
    private final EmailService emailService;

    @Autowired
    UserRestController(UserService userService, VerificationCodeService verificationCodeService, EmailService emailService) {
        this.userService = userService;
        this.verificationCodeService = verificationCodeService;
        this.emailService = emailService;
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Create a new user")
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "409", description = "User already exists", content = @Content)
    ResponseEntity<JsonResponse> signUp(
            @Valid @NonNull @RequestBody UserCreateDTO data
    ) {
        return userService.createUser(data)
                .map(this::createSuccessResponse)
                .orElse(ResponseEntity.status(HttpStatus.CONFLICT).body(JsonResponseDirector.createUnsuccessfulResponse("User already exists")));
    }

    private ResponseEntity<JsonResponse> createSuccessResponse(TokenDTO tk) {
        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithToken("User created successfully", tk.accessToken(), tk.refreshToken());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/verification-requests")
    public ResponseEntity<JsonResponse> sendVerificationCode(
            @Valid @RequestBody EmailDto data
    ) throws MessagingException {
        String code = verificationCodeService.generateAndSaveCodeFor(data.email());
        MailContent content = verificationCodeService.getMailContent(data.email(), code);

        emailService.send(content);

        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("The code was sent");
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/v2")
    ResponseEntity<JsonResponse> signUpWithVerificationCode(
            @Valid @NonNull @RequestBody UserCreateDTO data
    ) {
        if (verificationCodeService.validateCode(data.email(), data.code())) {
            return userService.createUser(data)
                .map(this::createSuccessResponse)
                .orElse(ResponseEntity.status(HttpStatus.CONFLICT).body(JsonResponseDirector.createUnsuccessfulResponse("User already exists")));
        }

        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid or expired code");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @GetMapping
    public ResponseEntity<JsonResponse> listUsers() {
        List<UserDTO> userDTOS = userService.getUsers();

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(userDTOS);
        return ResponseEntity.ok().body(response);
    }

    @PatchMapping("/{username}")
    public ResponseEntity<JsonResponse> updateUserRole(
            @PathVariable String username
    ) {
        UserDTO user = userService.getUserByUsername(username).get();

        try{
            user = userService.updateRole(user);

        }catch (IllegalArgumentException ex){
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Cannot demote neither promote user");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(user);
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<JsonResponse> getProfileData() {
        String username = getUsernameFromContext();
        UserDTO user = userService.getUserByUsername(username).get();

        UserProfileDTO userProfileDTO = new UserProfileDTO(user.name(), user.surname(), user.credit(), user.photoUrl());

        JsonResponse response = JsonResponseDirector.createSuccessfulResponseWithResults(userProfileDTO);
        return ResponseEntity.ok().body(response);
    }

    @PatchMapping("/credit")
    public ResponseEntity<JsonResponse> updateUserCredit(
            @Valid @RequestBody UserCreditUpdateDTO updateDTO
    ) {
        try{
            String username = getUsernameFromContext();
            Optional<UserDTO> updatedUser = userService.updateCredit(username, updateDTO);

            if (updatedUser.isEmpty()) {
                JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("User not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            JsonResponse response = JsonResponseDirector.createSuccessfulResponse("User credit updated successfully");
            return ResponseEntity.ok().body(response);

        }catch (IllegalArgumentException e){
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Price must be equal or greater than zero.");
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }
    }

    @PatchMapping("/profile")
    public ResponseEntity<JsonResponse> updateUserPhoto(
            @Valid @RequestBody UserPhotoUpdateDTO updateDTO
    ) {
        String username = getUsernameFromContext();
        Optional<UserDTO> updatedUser = userService.updatePhoto(username, updateDTO);

        if (updatedUser.isEmpty()) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("User photo updated successfully");
        return ResponseEntity.ok().body(response);

    }

    private String getUsernameFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        JwtUserDetails details = (JwtUserDetails) authentication.getPrincipal();

        return details.username();
    }
}
