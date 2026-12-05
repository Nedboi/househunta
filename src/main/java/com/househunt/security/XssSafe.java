package com.househunt.security;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom validation annotation to sanitize user input against XSS attacks
 * Uses XssSanitizer to clean HTML/JavaScript content
 */
@Documented
@Constraint(validatedBy = XssSafeValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface XssSafe {
    String message() default "Input contains potentially dangerous content";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * Whether to allow basic HTML formatting
     */
    boolean allowBasicFormatting() default false;
}