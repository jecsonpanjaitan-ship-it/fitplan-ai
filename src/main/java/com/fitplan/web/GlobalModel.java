package com.fitplan.web;

import com.fitplan.domain.AppUser;
import com.fitplan.service.UserService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

/** Menyediakan pengguna yang sedang masuk ke semua template sebagai "me". */
@ControllerAdvice
public class GlobalModel {

    private final UserService userService;

    public GlobalModel(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("me")
    public AppUser me(Principal principal) {
        return principal == null ? null : userService.byEmail(principal.getName());
    }
}
