package com.fitplan.web;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.ShoppingCategory;
import com.fitplan.domain.ShoppingItem;
import com.fitplan.service.ShoppingService;
import com.fitplan.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class ShoppingController {

    private final UserService userService;
    private final ShoppingService shoppingService;

    public ShoppingController(UserService userService, ShoppingService shoppingService) {
        this.userService = userService;
        this.shoppingService = shoppingService;
    }

    @GetMapping("/shopping")
    public String list(Principal principal, Model model) {
        AppUser user = userService.byEmail(principal.getName());
        List<ShoppingItem> items = shoppingService.current(user);
        model.addAttribute("groups", ShoppingService.grouped(items));
        model.addAttribute("progress", ShoppingService.progress(items));
        model.addAttribute("weekRange", DateText.weekRange(shoppingService.weekStart()));
        model.addAttribute("categories", ShoppingCategory.values());
        return "shopping";
    }

    @PostMapping("/shopping/generate")
    public String generate(Principal principal, RedirectAttributes redirect) {
        shoppingService.regenerate(userService.byEmail(principal.getName()));
        redirect.addFlashAttribute("flash", "Daftar belanja diperbarui dari rencana makan minggu ini.");
        return "redirect:/shopping";
    }

    @PostMapping("/shopping/add")
    public String add(@RequestParam String label, @RequestParam(required = false) ShoppingCategory category,
                      Principal principal, RedirectAttributes redirect) {
        try {
            shoppingService.add(userService.byEmail(principal.getName()), label, category);
            redirect.addFlashAttribute("flash", "Barang ditambahkan.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/shopping";
    }

    @PostMapping("/shopping/{id}/toggle")
    public String toggle(@PathVariable Long id, Principal principal) {
        shoppingService.toggle(userService.byEmail(principal.getName()), id);
        return "redirect:/shopping";
    }

    @PostMapping("/shopping/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal) {
        shoppingService.remove(userService.byEmail(principal.getName()), id);
        return "redirect:/shopping";
    }
}
