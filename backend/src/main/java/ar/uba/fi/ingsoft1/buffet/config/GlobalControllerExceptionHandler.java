package ar.uba.fi.ingsoft1.buffet.config;

import ar.uba.fi.ingsoft1.buffet.common.api.response.ApiResponseImplementation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice
public class GlobalControllerExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentInvalid(MethodArgumentNotValidException ex) {
        ApiResponseImplementation response = ApiResponseImplementation.createUnsuccessfulResponse("Invalid arguments supplied: " + ex.getBindingResult().getFieldError().getDefaultMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getResponse());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        ApiResponseImplementation response = ApiResponseImplementation.createUnsuccessfulResponse("Access is denied");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response.getResponse());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        if ("El precio no puede ser negativo".equals(ex.getMessage())) {
            ApiResponseImplementation response = ApiResponseImplementation.createUnsuccessfulResponse("Price must be equal or greater than zero.");
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response.getResponse());
        }

        ApiResponseImplementation response = ApiResponseImplementation.createUnsuccessfulResponse("Invalid request parameters: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response.getResponse());
    }
}