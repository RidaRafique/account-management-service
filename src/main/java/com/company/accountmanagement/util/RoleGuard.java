package com.company.accountmanagement.util;

import com.company.accountmanagement.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;

public class RoleGuard {

    private RoleGuard() {
    }

    public static void require(HttpServletRequest request, String... allowedRoles) {
        String role = (String) request.getAttribute("jwtRole");

        if (role == null)
            return;

        for (String allowed : allowedRoles) {
            if (allowed.equals(role))
                return;
        }

        throw new UnauthorizedException("Access denied for role: " + role);
    }
}
