package com.talentpulse.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.talentpulse.entity.User;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    /** Returns the currently authenticated User, or null if unauthenticated. */
    public static User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User user) {
            return user;
        }
        return null;
    }

    public static Long currentUserId() {
        User user = currentUser();
        return user != null ? user.getUserId() : null;
    }
}
