package com.fitplan.web;

import com.fitplan.domain.AppUser;
import com.fitplan.service.CheckInService;
import com.fitplan.service.EntryView;
import com.fitplan.service.MealService;
import com.fitplan.service.PlanService;
import com.fitplan.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class DashboardController {

    private final UserService userService;
    private final CheckInService checkInService;
    private final PlanService planService;
    private final MealService mealService;

    public DashboardController(UserService userService, CheckInService checkInService, PlanService planService,
                               MealService mealService) {
        this.userService = userService;
        this.checkInService = checkInService;
        this.planService = planService;
        this.mealService = mealService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        AppUser user = userService.byEmail(principal.getName());
        List<EntryView> week = checkInService.weekViews(user);
        LocalDate today = planService.today();
        EntryView todayEntry = week.stream().filter(e -> e.date().equals(today)).findFirst().orElse(null);
        int maxMinutes = week.stream()
                .mapToInt(e -> Math.max(e.checkedMinutes() == null ? 0 : e.checkedMinutes(),
                        e.minutes() == null ? 0 : e.minutes()))
                .max().orElse(30);
        model.addAttribute("maxMinutes", Math.max(maxMinutes, 30));
        model.addAttribute("todayMeals", mealService.week(user).stream()
                .filter(MealService.DayMeals::today).findFirst().orElse(null));
        model.addAttribute("week", week);
        model.addAttribute("todayEntry", todayEntry);
        model.addAttribute("summary", checkInService.summary(user));
        return "dashboard";
    }
}
