package org.example.session12.exception;

import lombok.extern.slf4j.Slf4j;
import org.example.session12.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(IllegalArgumentException e) {
        log.error("Bad Request: {}", e.getMessage(), e);
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(400, e.getMessage(), null));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException e) {
        log.error("Not Found: {}", e.getMessage(), e);
        return ResponseEntity.status(404)
                .body(new ApiResponse<>(404, e.getMessage(), null));
    }
}
