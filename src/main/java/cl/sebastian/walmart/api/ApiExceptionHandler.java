package cl.sebastian.walmart.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        String code = ex.getMessage();

        if ("WINDOW_NOT_FOUND".equals(code)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "WINDOW_NOT_FOUND"));
        }

        // Por ejemplo: postalCode sin cobertura
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "BAD_REQUEST", "message", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {
        String code = ex.getMessage();

        if ("WINDOW_SOLD_OUT".equals(code) || "ZONE_SOLD_OUT".equals(code)) {
            // 409 Conflict: la ventana o la zona se agotó mientras intentabas reservar
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", code));
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "CONFLICT", "message", ex.getMessage()));
    }
}
