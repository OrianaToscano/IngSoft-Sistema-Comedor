package ar.uba.fi.ingsoft1.buffet.user.password.reset;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("password-resets")
public class PasswordResetRestController {

    private final PasswordResetService passwordResetService;

    @Autowired
    public PasswordResetRestController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping
    public ResponseEntity<JsonResponse> forgotPassword(
            @Valid @NonNull @RequestBody ResetPasswordRequestDTO data
    ) throws MethodArgumentNotValidException {
        try {
            passwordResetService.processResetRequest(data.email());
        } catch (MessagingException e) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("An error ocurred while sending the email. Please try again later.");
            return ResponseEntity.internalServerError().body(response);
        }

        JsonResponse response = JsonResponseDirector.createSuccessfulResponse("If an account exists, a reset link has been sent.");

        return ResponseEntity.ok().body(response);
    }

    @PatchMapping
    public ResponseEntity<JsonResponse> resetPassword(
            @Valid @NonNull @RequestBody ResetPasswordDetailsDTO data
    ) {
        if (passwordResetService.resetPassword(data.token(), data.newPassword())) {
            JsonResponse response = JsonResponseDirector.createSuccessfulResponse("Password updated successfully.");
            return ResponseEntity.ok().body(response);
        } else {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid or expired token.");
            return ResponseEntity.badRequest().body(response);
        }
    }
}
