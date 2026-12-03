package com.fitplan.web;

import com.fitplan.domain.AppUser;
import com.fitplan.service.AssistantEngine;
import com.fitplan.service.AssistantService;
import com.fitplan.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class AssistantController {

    private final UserService userService;
    private final AssistantService assistantService;

    public AssistantController(UserService userService, AssistantService assistantService) {
        this.userService = userService;
        this.assistantService = assistantService;
    }

    @GetMapping("/assistant")
    public String chat(Principal principal, Model model) {
        AppUser user = userService.byEmail(principal.getName());
        model.addAttribute("messages", assistantService.history(user));
        model.addAttribute("suggestions", AssistantEngine.SUGGESTIONS);
        model.addAttribute("maxLength", AssistantEngine.MAX_LENGTH);
        model.addAttribute("mode", assistantService.modeLabel());
        return "assistant";
    }

    @PostMapping("/assistant/send")
    public String send(@RequestParam String text, Principal principal, RedirectAttributes redirect) {
        try {
            assistantService.send(userService.byEmail(principal.getName()), text);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/assistant";
    }

    @PostMapping("/assistant/{id}/apply")
    public String apply(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            redirect.addFlashAttribute("flash", assistantService.apply(userService.byEmail(principal.getName()), id));
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/assistant";
    }

    @PostMapping("/assistant/clear")
    public String clear(Principal principal, RedirectAttributes redirect) {
        assistantService.clear(userService.byEmail(principal.getName()));
        redirect.addFlashAttribute("flash", "Percakapan dihapus.");
        return "redirect:/assistant";
    }
}
