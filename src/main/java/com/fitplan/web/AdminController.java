package com.fitplan.web;

import com.fitplan.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/** Halaman admin (dibatasi ROLE_ADMIN di SecurityConfig). Hanya membaca data. */
@Controller
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/admin")
    public String overview(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("overview", adminService.overview(q));
        model.addAttribute("q", q == null ? "" : q);
        return "admin";
    }

    @GetMapping("/admin/users/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("d", adminService.detail(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pengguna tidak ditemukan.")));
        return "admin-user";
    }
}
