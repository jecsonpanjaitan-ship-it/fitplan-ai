package com.fitplan.config;

import com.fitplan.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Menyiapkan akun admin dari environment variable ADMIN_EMAIL, ADMIN_PASSWORD, dan ADMIN_NAME.
 * Kalau ADMIN_EMAIL atau ADMIN_PASSWORD kosong, tidak ada admin yang dibuat.
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserService userService;
    private final String email;
    private final String password;
    private final String name;

    public AdminBootstrap(UserService userService,
                          @Value("${app.admin.email:}") String email,
                          @Value("${app.admin.password:}") String password,
                          @Value("${app.admin.name:Admin}") String name) {
        this.userService = userService;
        this.email = email;
        this.password = password;
        this.name = name;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            log.info("Akun admin tidak disiapkan (ADMIN_EMAIL atau ADMIN_PASSWORD kosong).");
            return;
        }
        if (password.length() < 8) {
            log.warn("ADMIN_PASSWORD kurang dari 8 karakter, akun admin tidak dibuat.");
            return;
        }
        userService.ensureAdmin(email, name.isBlank() ? "Admin" : name, password);
        log.info("Akun admin siap: {}", email.trim().toLowerCase());
    }
}
