package com.fitplan.web;

import com.fitplan.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    public static class RegisterForm {
        @NotBlank(message = "Nama panggilan wajib diisi.")
        @Size(max = 80, message = "Nama maksimal 80 karakter.")
        private String displayName;

        @NotBlank(message = "Email wajib diisi.")
        @Email(message = "Format email belum sesuai, coba cek lagi ya.")
        @Size(max = 160, message = "Email terlalu panjang.")
        private String email;

        @NotBlank(message = "Kata sandi wajib diisi.")
        @Size(min = 8, max = 72, message = "Kata sandi minimal 8 karakter.")
        private String password;

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result) {
        if (!result.hasFieldErrors("email") && userService.emailTaken(form.getEmail())) {
            result.rejectValue("email", "taken", "Email ini sudah terdaftar. Coba masuk.");
        }
        if (result.hasErrors()) {
            form.setPassword(null);
            return "register";
        }
        userService.register(form.getEmail(), form.getDisplayName(), form.getPassword());
        return "redirect:/login?registered";
    }
}
