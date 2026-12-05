package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.Role;
import com.fitplan.repo.UserAvatarRepository;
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
    private final UserAvatarRepository avatars;

    public UserService(UserRepository users, PasswordEncoder encoder, UserAvatarRepository avatars) {
        this.users = users;
        this.avatars = avatars;
        this.encoder = encoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser user = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Pengguna tidak ditemukan"));
        return User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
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
        avatars.deleteById(user.getId());
        users.deleteById(user.getId());
    }

    @Transactional
    public void markOnboardingDone(AppUser user) {
        AppUser managed = users.findById(user.getId()).orElseThrow();
        managed.setOnboardingDone(true);
    }

    /**
     * Membuat akun admin, atau menjadikan akun yang sudah ada sebagai admin.
     * Kata sandi akun yang sudah ada tidak diubah.
     */
    @Transactional
    public AppUser ensureAdmin(String email, String displayName, String rawPassword) {
        String normalized = email.trim().toLowerCase();
        AppUser admin = users.findByEmailIgnoreCase(normalized).orElse(null);
        if (admin == null) {
            admin = users.save(new AppUser(normalized, encoder.encode(rawPassword), displayName.trim()));
        }
        admin.setRole(Role.ADMIN);
        admin.setOnboardingDone(true);
        return admin;
    }
}
