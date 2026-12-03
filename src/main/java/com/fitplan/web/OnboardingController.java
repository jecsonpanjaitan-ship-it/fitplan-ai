package com.fitplan.web;

import com.fitplan.domain.AppUser;
import com.fitplan.service.OnboardingService;
import com.fitplan.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/onboarding")
public class OnboardingController {

    private final OnboardingService onboarding;
    private final UserService userService;

    public OnboardingController(OnboardingService onboarding, UserService userService) {
        this.onboarding = onboarding;
        this.userService = userService;
    }

    @GetMapping
    public String start() {
        return "redirect:/onboarding/1";
    }

    @GetMapping("/{step}")
    public String show(@PathVariable int step, Principal principal, Model model) {
        if (step < 1 || step > OnboardingService.TOTAL_STEPS) {
            return "redirect:/onboarding/1";
        }
        AppUser user = userService.byEmail(principal.getName());
        model.addAttribute("view", onboarding.view(user, step));
        return "onboarding";
    }

    @PostMapping("/{step}")
    public String save(@PathVariable int step,
                       @RequestParam(name = "choice", required = false) List<String> choice,
                       @RequestParam(name = "action", defaultValue = "next") String action,
                       Principal principal, Model model) {
        if (step < 1 || step > OnboardingService.TOTAL_STEPS) {
            return "redirect:/onboarding/1";
        }
        if ("back".equals(action)) {
            return "redirect:/onboarding/" + Math.max(1, step - 1);
        }
        AppUser user = userService.byEmail(principal.getName());
        Optional<String> error = onboarding.apply(user, step, choice);
        if (error.isPresent()) {
            model.addAttribute("view", onboarding.view(user, step));
            model.addAttribute("error", error.get());
            return "onboarding";
        }
        if (step == OnboardingService.TOTAL_STEPS) {
            onboarding.finish(user);
            return "redirect:/dashboard";
        }
        return "redirect:/onboarding/" + (step + 1);
    }
}
