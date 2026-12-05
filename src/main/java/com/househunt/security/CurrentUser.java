package com.househunt.security;

import org.springframework.security.core.Authentication;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * Resolves the authenticated user's id.
 *
 * <p>Prefers the {@code userId} request attribute populated by
 * {@link JwtAuthenticationFilter}, falling back to the authentication name
 * (which the JWT filter sets to the user id).</p>
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static Long id(Authentication authentication) {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            Object value = attrs.getAttribute("userId", RequestAttributes.SCOPE_REQUEST);
            if (value instanceof Long longValue) {
                return longValue;
            }
            if (value != null) {
                try {
                    return Long.valueOf(value.toString());
                } catch (NumberFormatException ignored) {
                    // fall through
                }
            }
        }
        if (authentication != null && authentication.getName() != null) {
            try {
                return Long.valueOf(authentication.getName());
            } catch (NumberFormatException ignored) {
                // fall through
            }
        }
        throw new IllegalStateException("No authenticated user in the current request");
    }
}