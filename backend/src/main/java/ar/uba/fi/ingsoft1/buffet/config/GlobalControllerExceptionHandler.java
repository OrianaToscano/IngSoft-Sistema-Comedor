package ar.uba.fi.ingsoft1.buffet.config;

import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponse;
import ar.uba.fi.ingsoft1.buffet.common.api.response.JsonResponseDirector;
import org.springdoc.api.OpenApiResourceNotFoundException;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.data.crossstore.ChangeSetPersister;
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
    public ResponseEntity<Map<String, Object>> handleAccessDenied() {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Access is denied");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(OpenApiResourceNotFoundException.class)
    public ResponseEntity<JsonResponse> handleNotFound() {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("The requested resource was not found.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        if ("El precio no puede ser negativo".equals(ex.getMessage())) {
            JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Price must be equal or greater than zero.");
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }

        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid request parameters: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleHttpMessageNotReadable() {
        JsonResponse response = JsonResponseDirector.createUnsuccessfulResponse("Invalid request body");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

}