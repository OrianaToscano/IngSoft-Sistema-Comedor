package ar.uba.fi.ingsoft1.buffet.config;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import ar.uba.fi.ingsoft1.buffet.common.exception.IngredientNotFoundException;
import ar.uba.fi.ingsoft1.buffet.common.exception.PurchasableNotFoundException;
import jakarta.mail.MessagingException;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalControllerExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentInvalid(MethodArgumentNotValidException ex) {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid arguments supplied: " + ex.getBindingResult().getFieldError().getDefaultMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse(ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler({OpenApiResourceNotFoundException.class, PurchasableNotFoundException.class, IngredientNotFoundException.class})
    public ResponseEntity<JsonResponse> handleNotFound() {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("The requested resource was not found.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException ex) {

        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid request parameters: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleHttpMessageNotReadable() {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid request body");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<JsonResponse> handleIllegalStateException(IllegalStateException ex) {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse(ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(MessagingException.class)
    public ResponseEntity<JsonResponse> handleMessagingException() {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("An error occurred while sending the email. Please try again later.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}