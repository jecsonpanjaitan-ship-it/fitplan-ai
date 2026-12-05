package com.fitplan.config;

import com.fitplan.domain.AppUser;
import com.fitplan.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

/** Arahkan pengguna yang belum selesai onboarding ke langkah 1. */
public class OnboardingInterceptor implements HandlerInterceptor {

    private final UserService userService;

    public OnboardingInterceptor(UserService userService) {
        this.userService = userService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return true;
        }
        AppUser user = userService.byEmail(auth.getName());
        if (user.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/admin");
            return false;
        }
        if (!user.isOnboardingDone()) {
            response.sendRedirect(request.getContextPath() + "/onboarding/1");
            return false;
        }
        return true;
    }
}
