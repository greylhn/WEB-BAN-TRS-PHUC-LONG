package com.phuclong.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Redirects users after login based on their database role.
 */
@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        response.sendRedirect(request.getContextPath() + resolveTargetUrl(authentication));
    }

    /**
     * Resolves the post-login landing path based on the authenticated user's role.
     */
    public static String resolveTargetUrl(Authentication authentication) {
        if (authentication == null) {
            return "/";
        }
        Set<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        if (roles.contains("ROLE_ADMIN") || roles.contains("ROLE_MANAGER")) {
            return "/staff/dashboard";
        }
        if (roles.contains("ROLE_STAFF") || roles.contains("ROLE_EMPLOYEE")) {
            return "/staff/orders";
        }
        return "/";
    }
}
