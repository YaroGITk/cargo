package com.example.cargotransport.security;

import com.example.cargotransport.exception.BusinessValidationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static AppUserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUserPrincipal principal)) {
            throw new BusinessValidationException("Пользователь не аутентифицирован");
        }
        return principal;
    }

    public static Long requireCurrentDriverId() {
        Long driverId = getCurrentUser().getDriverId();
        if (driverId == null) {
            throw new BusinessValidationException("Для аккаунта не привязан driver_id");
        }
        return driverId;
    }
}
