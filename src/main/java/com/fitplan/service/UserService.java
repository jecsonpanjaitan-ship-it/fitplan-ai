package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.repo.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Pengguna tidak ditemukan"));
        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles("USER")
                .build();
    }

    @Transactional(readOnly = true)
    public AppUser byEmail(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Pengguna tidak ditemukan"));
    }

    @Transactional(readOnly = true)
    public boolean emailTaken(String email) {
        return users.existsByEmailIgnoreCase(email.trim());
    }

    @Transactional
    public AppUser register(String email, String displayName, String rawPassword) {
        String normalized = email.trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(normalized)) {
            throw new IllegalArgumentException("Email ini sudah terdaftar. Coba masuk.");
        }
        return users.save(new AppUser(normalized, encoder.encode(rawPassword), displayName.trim()));
    }

    @Transactional
    public void updateDisplayName(AppUser user, String displayName) {
        users.findById(user.getId()).orElseThrow().setDisplayName(displayName.trim());
    }

    @Transactional
    public void delete(AppUser user) {
        users.deleteById(user.getId());
    }

    @Transactional
    public void markOnboardingDone(AppUser user) {
        AppUser managed = users.findById(user.getId()).orElseThrow();
        managed.setOnboardingDone(true);
    }
}
