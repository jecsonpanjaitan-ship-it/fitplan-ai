package com.fitplan.web;

import com.fitplan.domain.AppUser;
import com.fitplan.service.CheckInService;
import com.fitplan.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class ProgressController {

    private final UserService userService;
    private final CheckInService checkInService;

    public ProgressController(UserService userService, CheckInService checkInService) {
        this.userService = userService;
        this.checkInService = checkInService;
    }

    @GetMapping("/progress")
    public String progress(Principal principal, Model model) {
        AppUser user = userService.byEmail(principal.getName());
        model.addAttribute("summary", checkInService.summary(user));
        model.addAttribute("history", checkInService.recent(user));
        return "progress";
    }
}
