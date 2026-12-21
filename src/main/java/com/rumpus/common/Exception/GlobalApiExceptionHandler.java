package com.rumpus.common.Exception;

import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import com.rumpus.common.Exception.User.UserAlreadyExistsException;
import com.rumpus.common.Exception.User.UserCreationException;
import com.rumpus.common.Exception.DTO.ApiErrorResponse;

/**
 * Global REST API exception handler.
 *
 * Centralizes exception handling across application controllers and
 * provides consistent, structured error responses.
 *
 * Handles:
 * - Domain-specific user exceptions
 * - JSON parsing and deserialization errors
 * - Jakarta Bean Validation failures
 * - Unexpected application exceptions
 */
@RestControllerAdvice
public class GlobalApiExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalApiExceptionHandler.class);

    /**
     * Builds a standardized API error response.
     */
    private ResponseEntity<ApiErrorResponse> buildResponse(
            HttpStatus status,
            String code,
            String message,
            WebRequest request) {

        ApiErrorResponse response = new ApiErrorResponse(
                java.time.Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                code,
                message,
                request.getDescription(false).replace("uri=", ""));

        return ResponseEntity.status(status).body(response);
    }

    // =========================================================================
    // User Exceptions
    // =========================================================================

    /**
     * Handles attempts to create a user that already exists.
     */
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleUserExists(
            UserAlreadyExistsException ex,
            WebRequest request) {

        logger.warn("User already exists: {}", ex.getMessage());

        return buildResponse(
                HttpStatus.CONFLICT,
                "USER_ALREADY_EXISTS",
                ex.getMessage(),
                request);
    }

    /**
     * Handles user creation failures.
     */
    @ExceptionHandler(UserCreationException.class)
    public ResponseEntity<ApiErrorResponse> handleUserCreation(
            UserCreationException ex,
            WebRequest request) {

        logger.error("User creation failed", ex);

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "USER_CREATION_FAILED",
                ex.getMessage(),
                request);
    }

    // =========================================================================
    // Request Deserialization
    // =========================================================================

    /**
     * Handles malformed JSON and Jackson deserialization errors.
     *
     * Includes invalid enum values, UUIDs, and incompatible field types.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableMessage(
            HttpMessageNotReadableException ex,
            WebRequest request) {

        Throwable cause = ex.getMostSpecificCause();

        String message = "Invalid request body.";
        String code = "INVALID_REQUEST_BODY";

        if (cause instanceof InvalidFormatException invalidFormat) {

            String field = invalidFormat.getPath().stream()
                    .map(reference -> reference.getFieldName())
                    .filter(name -> name != null)
                    .collect(Collectors.joining("."));

            String rejectedValue = String.valueOf(invalidFormat.getValue());

            String targetType = invalidFormat.getTargetType().getSimpleName();

            message = String.format(
                    "Invalid value '%s' for field '%s'. Expected type: %s.",
                    rejectedValue,
                    field,
                    targetType);

            code = "INVALID_FIELD_VALUE";
        }

        logger.warn("Request deserialization failed: {}", message, ex);

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                code,
                message,
                request);
    }

    // =========================================================================
    // Bean Validation
    // =========================================================================

    /**
     * Handles Jakarta Bean Validation failures.
     *
     * For example: @NotNull, @NotBlank, @Size, etc.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            WebRequest request) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        logger.warn("Request validation failed: {}", message);

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED",
                message,
                request);
    }

    // =========================================================================
    // Generic Exceptions
    // =========================================================================

    /**
     * Handles unexpected application exceptions.
     *
     * Prevents internal exception details from being exposed to clients.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(
            Exception ex,
            WebRequest request) {

        logger.error("Unexpected application exception", ex);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred.",
                request);
    }
}
