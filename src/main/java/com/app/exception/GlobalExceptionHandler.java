package com.app.exception;

import com.app.response.ApiError;
import com.app.response.ApiResponse;
import com.app.service.AsyncLoggerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.Instant;
import java.util.List;

/*Central @RestControllerAdvice: catches the app's exception types (bad
  input, conflicting state, duplicate resource, validation, oversized upload)
  and turns each into the documented {success:false, error:{...}} JSON shape.*/

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final AsyncLoggerService asyncLoggerService;

    public GlobalExceptionHandler(AsyncLoggerService asyncLoggerService) {
        this.asyncLoggerService = asyncLoggerService;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException e, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "BAD_REQUEST", e.getMessage(), null, request);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalState(IllegalStateException e, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, "CONFLICT", e.getMessage(), null, request);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateResource(DuplicateResourceException e, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, "CONFLICT", e.getMessage(), null, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e, HttpServletRequest request) {
        List<ApiError.FieldError> details = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ApiError.FieldError(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "The provided data is invalid", details, request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxSizeException(HttpServletRequest request) {
        // returns 413 Payload Too Large
        return buildErrorResponse(HttpStatus.PAYLOAD_TOO_LARGE, "PAYLOAD_TOO_LARGE", "Image size must be less than 5 MB", null, request);

    }

    private ResponseEntity<ApiResponse<Void>> buildErrorResponse(
            HttpStatus status, String code, String message, List<ApiError.FieldError> details, HttpServletRequest request) {

        // every exception handler above funnels through here, so this is the one spot
        // that needs a logError() call to capture all of them
        asyncLoggerService.logError(String.format("%s %s -> [%d %s] %s",
                request.getMethod(), request.getRequestURI(), status.value(), code, message));

        ApiResponse<Void> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setError(new ApiError(code, message, details));
        response.setTimestamp(Instant.now().toString());
        response.setPath(request.getRequestURI());
        return ResponseEntity.status(status).body(response);
    }
}