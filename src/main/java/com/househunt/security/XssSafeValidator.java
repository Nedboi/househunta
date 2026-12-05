package com.househunt.security;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Validator for @XssSafe annotation
 * Sanitizes user input to prevent XSS attacks
 */
@Component
public class XssSafeValidator implements ConstraintValidator<XssSafe, String> {

    @Autowired
    private XssSanitizer xssSanitizer;

    private boolean allowBasicFormatting;

    @Override
    public void initialize(XssSafe constraintAnnotation) {
        this.allowBasicFormatting = constraintAnnotation.allowBasicFormatting();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // null values are handled by @NotNull/@NotBlank if needed
        }

        // Check for dangerous content
        if (xssSanitizer.containsDangerousContent(value)) {
            return false;
        }

        // The actual sanitization happens in the service layer
        // This validator just checks if the content is safe
        return true;
    }

    /**
     * Sanitize the input value
     * Call this method in the service layer to clean the input
     */
    public String sanitize(String value) {
        if (value == null) {
            return null;
        }

        if (allowBasicFormatting) {
            return xssSanitizer.sanitizeWithBasicFormatting(value);
        }

        return xssSanitizer.sanitize(value);
    }
}