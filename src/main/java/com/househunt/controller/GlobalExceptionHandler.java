package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.exception.AccessDeniedException;
import com.househunt.exception.AuthenticationException;
import com.househunt.exception.ResourceConflictException;
import com.househunt.exception.ResourceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global Exception Handler
 * 
 * Handles all exceptions across all controllers and returns standardized
 * ApiResponse.
 * API-07: All error responses now include X-Request-ID header
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

        /**
         * Handle ResourceNotFoundException
         */
        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiResponse<?>> handleResourceNotFoundException(ResourceNotFoundException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Resource not found: {}", ex.getMessage());

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("RESOURCE_NOT_FOUND")
                                .details(ex.getMessage())
                                .build();

                ApiResponse<?> response = ApiResponse.error(
                                HttpStatus.NOT_FOUND.value(),
                                "Resource not found",
                                errorDetails);

                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle ResourceConflictException
         */
        @ExceptionHandler(ResourceConflictException.class)
        public ResponseEntity<ApiResponse<?>> handleResourceConflictException(ResourceConflictException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Resource conflict: {}", ex.getMessage());

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("RESOURCE_CONFLICT")
                                .details(ex.getMessage())
                                .build();

                ApiResponse<?> response = ApiResponse.error(
                                HttpStatus.CONFLICT.value(),
                                "Resource already exists",
                                errorDetails);

                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle AuthenticationException
         */
        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<ApiResponse<?>> handleAuthenticationException(AuthenticationException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Authentication error: {}", ex.getMessage());

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("AUTHENTICATION_FAILED")
                                .details(ex.getMessage())
                                .build();

                ApiResponse<?> response = ApiResponse.error(
                                HttpStatus.UNAUTHORIZED.value(),
                                "Authentication failed",
                                errorDetails);

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle AccessDeniedException
         */
        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ApiResponse<?>> handleAccessDeniedException(AccessDeniedException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Access denied: {}", ex.getMessage());

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("ACCESS_DENIED")
                                .details(ex.getMessage())
                                .build();

                ApiResponse<?> response = ApiResponse.error(
                                HttpStatus.FORBIDDEN.value(),
                                "Access denied",
                                errorDetails);

                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle validation errors from @Valid annotated request bodies
         */
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiResponse<?>> handleValidationExceptions(MethodArgumentNotValidException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Validation error: {}", ex.getMessage());

                Map<String, String> errors = new HashMap<>();
                ex.getBindingResult().getAllErrors().forEach((error) -> {
                        String fieldName = (error instanceof FieldError fe) ? fe.getField() : error.getObjectName();
                        String errorMessage = error.getDefaultMessage();
                        errors.put(fieldName, errorMessage);
                });

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("VALIDATION_FAILED")
                                .details("One or more fields have invalid values")
                                .build();

                ApiResponse<?> response = ApiResponse.<Map<String, String>>builder()
                                .timestamp(LocalDateTime.now())
                                .status(HttpStatus.BAD_REQUEST.value())
                                .message("Validation failed")
                                .success(false)
                                .data(errors)
                                .error(errorDetails)
                                .build();

                return ResponseEntity.badRequest()
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

/**
         * Handle HandlerMethodValidationException (Spring Boot 3.2+ method-level
         * validation)
         */
        @ExceptionHandler(HandlerMethodValidationException.class)
        public ResponseEntity<ApiResponse<?>> handleHandlerMethodValidation(HandlerMethodValidationException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Method validation error: {}", ex.getMessage());

                Map<String, String> errors = new HashMap<>();
                ex.getParameterValidationResults().forEach(pvr -> {
                        pvr.getResolvableErrors().forEach(error -> {
                                String fieldName = "unknown";
                                if (pvr.getMethodParameter() != null) {
                                    java.lang.reflect.Method method = pvr.getMethodParameter().getMethod();
                                    if (method != null && method.getParameterCount() > 0) {
                                        fieldName = method.getParameters()[0].getName();
                                    }
                                }
                                String errorMessage = error.getDefaultMessage();
                                errors.put(fieldName, errorMessage != null ? errorMessage : "Invalid value");
                        });
                });

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("VALIDATION_FAILED")
                                .details("One or more fields have invalid values")
                                .build();

                ApiResponse<?> response = ApiResponse.<Map<String, String>>builder()
                                .timestamp(LocalDateTime.now())
                                .status(HttpStatus.BAD_REQUEST.value())
                                .message("Validation failed")
                                .success(false)
                                .data(errors)
                                .error(errorDetails)
                                .build();

                return ResponseEntity.badRequest()
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle ConstraintViolationException (Hibernate/JPA level validation)
         */
        @ExceptionHandler(ConstraintViolationException.class)
        public ResponseEntity<ApiResponse<?>> handleConstraintViolation(ConstraintViolationException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Constraint violation: {}", ex.getMessage());

                Map<String, String> errors = new HashMap<>();
                ex.getConstraintViolations().forEach(cv -> {
                        String path = cv.getPropertyPath().toString();
                        String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
                        errors.put(field, cv.getMessage());
                });

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("VALIDATION_FAILED")
                                .details("One or more fields have invalid values")
                                .build();

                ApiResponse<?> response = ApiResponse.<Map<String, String>>builder()
                                .timestamp(LocalDateTime.now())
                                .status(HttpStatus.BAD_REQUEST.value())
                                .message("Validation failed")
                                .success(false)
                                .data(errors)
                                .error(errorDetails)
                                .build();

                return ResponseEntity.badRequest()
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle MethodArgumentTypeMismatchException
         */
        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ApiResponse<?>> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Type mismatch: {}", ex.getMessage());

                String fieldName = ex.getName();
                Class<?> requiredType = ex.getRequiredType();
                String expectedType = requiredType != null ? requiredType.getSimpleName() : "unknown";
                Object value = ex.getValue();
                String actualValue = value != null ? value.toString() : "null";

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("INVALID_PARAMETER")
                                .field(fieldName)
                                .details(String.format("Expected type '%s' but received '%s'", expectedType,
                                                actualValue))
                                .build();

                ApiResponse<?> response = ApiResponse.error(
                                HttpStatus.BAD_REQUEST.value(),
                                "Invalid parameter type",
                                errorDetails);

                return ResponseEntity.badRequest()
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle IllegalArgumentException
         */
        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ApiResponse<?>> handleIllegalArgumentException(IllegalArgumentException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Illegal argument: {}", ex.getMessage());

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("INVALID_ARGUMENT")
                                .details(ex.getMessage())
                                .build();

                ApiResponse<?> response = ApiResponse.error(
                                HttpStatus.BAD_REQUEST.value(),
                                "Invalid argument",
                                errorDetails);

                return ResponseEntity.badRequest()
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle IllegalStateException
         */
        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ApiResponse<?>> handleIllegalStateException(IllegalStateException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Illegal state: {}", ex.getMessage());

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("INVALID_STATE")
                                .details(ex.getMessage())
                                .build();

                ApiResponse<?> response = ApiResponse.error(
                                HttpStatus.BAD_REQUEST.value(),
                                "Invalid state",
                                errorDetails);

                return ResponseEntity.badRequest()
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle BadCredentialsException (authentication failure)
         */
        @ExceptionHandler(BadCredentialsException.class)
        public ResponseEntity<ApiResponse<?>> handleBadCredentialsException(BadCredentialsException ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.warn("Bad credentials: {}", ex.getMessage());

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("INVALID_CREDENTIALS")
                                .details(ex.getMessage())
                                .build();

                ApiResponse<?> response = ApiResponse.error(
                                HttpStatus.UNAUTHORIZED.value(),
                                "Invalid email or password",
                                errorDetails);

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }

        /**
         * Handle generic exceptions
         */
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<?>> handleGenericException(Exception ex,
                        jakarta.servlet.http.HttpServletRequest request) {
                log.error("Unexpected error: ", ex);

                ApiResponse.ErrorDetails errorDetails = ApiResponse.ErrorDetails.builder()
                                .code("INTERNAL_ERROR")
                                .details("An unexpected error occurred. Please try again later.")
                                .build();

                ApiResponse<?> response = ApiResponse.error(
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                "Internal server error",
                                errorDetails);

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .header("X-Request-ID", request != null ? request.getHeader("X-Request-ID") : "unknown")
                                .body(response);
        }
}
