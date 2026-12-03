package com.fitplan.web;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.CheckInStatus;
import com.fitplan.domain.Feeling;
import com.fitplan.service.CheckInForm;
import com.fitplan.service.CheckInService;
import com.fitplan.service.EntryView;
import com.fitplan.service.PlanService;
import com.fitplan.service.ProgressSummary;
import com.fitplan.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class PlanController {

    private static final String[] MONTHS = {"Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli",
            "Agustus", "September", "Oktober", "November", "Desember"};
    private static final List<Integer> MINUTE_CHOICES = List.of(15, 20, 30, 45, 60);

    private final UserService userService;
    private final CheckInService checkInService;

    public PlanController(UserService userService, CheckInService checkInService) {
        this.userService = userService;
        this.checkInService = checkInService;
    }

    @GetMapping("/plan")
    public String plan(Principal principal, Model model) {
        AppUser user = userService.byEmail(principal.getName());
        List<EntryView> week = checkInService.weekViews(user);
        model.addAttribute("week", week);
        model.addAttribute("weekRange", weekRange(week));
        model.addAttribute("summary", checkInService.summary(user));
        return "plan";
    }

    @GetMapping("/plan/{id}/checkin")
    public String checkInForm(@PathVariable Long id, Principal principal, Model model) {
        AppUser user = userService.byEmail(principal.getName());
        fillCheckInModel(model, checkInService.entryView(user, id));
        model.addAttribute("form", checkInService.formFor(user, id));
        return "checkin";
    }

    @PostMapping("/plan/{id}/checkin")
    public String checkIn(@PathVariable Long id,
                          @Valid @ModelAttribute("form") CheckInForm form,
                          BindingResult result,
                          Principal principal, Model model, RedirectAttributes redirect) {
        AppUser user = userService.byEmail(principal.getName());
        if (result.hasErrors()) {
            fillCheckInModel(model, checkInService.entryView(user, id));
            return "checkin";
        }
        try {
            ProgressSummary summary = checkInService.checkIn(user, id, form);
            redirect.addFlashAttribute("flash", flashFor(form.getStatus(), summary));
            return "redirect:/plan";
        } catch (IllegalArgumentException ex) {
            fillCheckInModel(model, checkInService.entryView(user, id));
            model.addAttribute("error", ex.getMessage());
            return "checkin";
        }
    }

    private void fillCheckInModel(Model model, EntryView entry) {
        model.addAttribute("entry", entry);
        model.addAttribute("statuses", CheckInStatus.values());
        model.addAttribute("feelings", Feeling.values());
        model.addAttribute("minuteChoices", MINUTE_CHOICES);
    }

    private static String flashFor(CheckInStatus status, ProgressSummary s) {
        String base = switch (status) {
            case DONE -> "Check-in tersimpan. Mantap!";
            case PARTIAL -> "Check-in tersimpan. Sebagian pun tetap dihitung.";
            case MISSED -> "Check-in tersimpan. Tidak apa-apa, besok lanjut lagi.";
        };
        return base + " Streak kamu " + s.streak() + " hari, konsistensi " + s.scorePercent() + "%.";
    }

    private static String weekRange(List<EntryView> week) {
        if (week.isEmpty()) {
            return "";
        }
        LocalDate first = week.get(0).date();
        LocalDate last = week.get(week.size() - 1).date();
        String endMonth = MONTHS[last.getMonthValue() - 1];
        if (first.getMonthValue() == last.getMonthValue()) {
            return first.getDayOfMonth() + "–" + last.getDayOfMonth() + " " + endMonth;
        }
        return first.getDayOfMonth() + " " + MONTHS[first.getMonthValue() - 1] + " – "
                + last.getDayOfMonth() + " " + endMonth;
    }
}
