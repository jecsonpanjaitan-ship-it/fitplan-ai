package com.fitplan.web;

import com.fitplan.domain.AppUser;
import com.fitplan.service.AvatarService;
import com.fitplan.service.UserService;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.time.Duration;

@Controller
public class AvatarController {

    private final UserService userService;
    private final AvatarService avatarService;

    public AvatarController(UserService userService, AvatarService avatarService) {
        this.userService = userService;
        this.avatarService = avatarService;
    }

    /** Foto hanya boleh dilihat pemiliknya dan admin. */
    @GetMapping("/avatar/{id}")
    public ResponseEntity<byte[]> show(@PathVariable Long id, Principal principal) {
        AppUser me = userService.byEmail(principal.getName());
        if (!me.getId().equals(id) && !me.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return avatarService.find(id)
                .map(bytes -> ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_JPEG)
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
                        .body(bytes))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/profile/avatar")
    public String upload(@RequestParam("photo") MultipartFile photo, Principal principal,
                         RedirectAttributes redirect) throws IOException {
        AppUser user = userService.byEmail(principal.getName());
        try {
            avatarService.save(user, photo.getBytes());
            redirect.addFlashAttribute("flash", "Foto profil diperbarui.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/avatar/delete")
    public String delete(Principal principal, RedirectAttributes redirect) {
        avatarService.remove(userService.byEmail(principal.getName()));
        redirect.addFlashAttribute("flash", "Foto profil dihapus.");
        return "redirect:/profile";
    }
}
