package com.fitplan.web;

import com.fitplan.domain.AppUser;
import com.fitplan.service.MealService;
import com.fitplan.service.MealService.DayMeals;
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
public class MealController {

    private final UserService userService;
    private final MealService mealService;

    public MealController(UserService userService, MealService mealService) {
        this.userService = userService;
        this.mealService = mealService;
    }

    @GetMapping("/meals")
    public String meals(Principal principal, Model model) {
        AppUser user = userService.byEmail(principal.getName());
        List<DayMeals> week = mealService.week(user);
        model.addAttribute("week", week);
        model.addAttribute("todayMeals", week.stream().filter(DayMeals::today).findFirst().orElse(null));
        model.addAttribute("prefs", mealService.preferences(user));
        return "meals";
    }

    @GetMapping("/meals/{entryId}")
    public String detail(@PathVariable Long entryId, Principal principal, Model model) {
        AppUser user = userService.byEmail(principal.getName());
        model.addAttribute("item", mealService.item(user, entryId));
        return "meal-detail";
    }

    @PostMapping("/meals/{entryId}/swap")
    public String swap(@PathVariable Long entryId, @RequestParam(defaultValue = "list") String back,
                       Principal principal, RedirectAttributes redirect) {
        AppUser user = userService.byEmail(principal.getName());
        var item = mealService.swap(user, entryId);
        redirect.addFlashAttribute("flash", "Menu diganti menjadi " + item.recipe().name() + ".");
        return "detail".equals(back) ? "redirect:/meals/" + entryId : "redirect:/meals";
    }
}
