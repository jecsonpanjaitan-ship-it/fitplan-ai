package com.fitplan.web;

import com.fitplan.domain.ActivityLevel;
import com.fitplan.domain.AppUser;
import com.fitplan.domain.Equipment;
import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.Goal;
import com.fitplan.service.ProfileForm;
import com.fitplan.service.ProfileService;
import com.fitplan.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class ProfileController {

    private static final List<Integer> SESSION_CHOICES = List.of(1, 2, 3, 4, 5, 6, 7);
    private static final List<Integer> MINUTE_CHOICES = List.of(15, 20, 30, 45, 60, 90);

    private final UserService userService;
    private final ProfileService profileService;

    public ProfileController(UserService userService, ProfileService profileService) {
        this.userService = userService;
        this.profileService = profileService;
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        AppUser user = userService.byEmail(principal.getName());
        model.addAttribute("form", profileService.formFor(user));
        fillOptions(model, user);
        return "profile";
    }

    @PostMapping("/profile")
    public String save(@Valid @ModelAttribute("form") ProfileForm form, BindingResult result,
                       Principal principal, Model model, RedirectAttributes redirect) {
        AppUser user = userService.byEmail(principal.getName());
        if (result.hasErrors()) {
            fillOptions(model, user);
            return "profile";
        }
        profileService.save(user, form);
        redirect.addFlashAttribute("flash", "Profil tersimpan. Tekan \"Perbarui rencana\" agar rencana mengikuti perubahan.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/regenerate")
    public String regenerate(@RequestParam(defaultValue = "false") boolean workouts,
                             @RequestParam(defaultValue = "false") boolean meals,
                             @RequestParam(defaultValue = "false") boolean shopping,
                             Principal principal, RedirectAttributes redirect) {
        if (!workouts && !meals && !shopping) {
            redirect.addFlashAttribute("error", "Pilih minimal satu bagian yang ingin diperbarui.");
            return "redirect:/profile";
        }
        var result = profileService.regeneratePlans(userService.byEmail(principal.getName()), workouts, meals, shopping);
        java.util.List<String> parts = new java.util.ArrayList<>();
        if (workouts) {
            parts.add(result.workoutDays() + " hari latihan");
        }
        if (meals) {
            parts.add(result.meals() + " menu");
        }
        if (shopping) {
            parts.add(result.shoppingItems() + " barang belanja");
        }
        redirect.addFlashAttribute("flash", "Rencana diperbarui: " + String.join(", ", parts)
                + ". Hari yang sudah lewat atau sudah di-check-in tidak diubah.");
        return "redirect:/profile";
    }

    @PostMapping("/profile/delete")
    public String delete(@RequestParam String confirm, Principal principal, HttpServletRequest request,
                         RedirectAttributes redirect) throws ServletException {
        if (!"HAPUS".equals(confirm.trim())) {
            redirect.addFlashAttribute("error", "Ketik HAPUS (huruf besar) untuk menghapus akun.");
            return "redirect:/profile";
        }
        profileService.deleteAccount(userService.byEmail(principal.getName()));
        request.logout();
        return "redirect:/login?deleted";
    }

    private void fillOptions(Model model, AppUser user) {
        model.addAttribute("goals", Goal.values());
        model.addAttribute("activityLevels", ActivityLevel.values());
        model.addAttribute("foodOptions", FoodPreference.values());
        model.addAttribute("equipmentOptions", Equipment.values());
        model.addAttribute("sessionChoices", SESSION_CHOICES);
        model.addAttribute("minuteChoices", MINUTE_CHOICES);
        model.addAttribute("levelLabel", profileService.levelLabel(user));
    }
}
