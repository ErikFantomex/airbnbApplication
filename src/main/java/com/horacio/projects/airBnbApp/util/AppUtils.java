package com.horacio.projects.airBnbApp.util;

import com.horacio.projects.airBnbApp.entity.User;
import com.horacio.projects.airBnbApp.exception.UnAuthorisedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AppUtils {

    private AppUtils() {
    }

    public static User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User user)) {
            throw new UnAuthorisedException("User is not authenticated");
        }
        return user;
    }
}
