package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.AssistantAction;
import com.fitplan.domain.ChatMessage;
import com.fitplan.domain.ChatRole;
import com.fitplan.domain.FoodPreference;
import com.fitplan.repo.ChatMessageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssistantService {

    private final ChatMessageRepository messages;
    private final PlanService planService;
    private final ProfileService profileService;
    private final ShoppingService shoppingService;
    private final CheckInService checkInService;
    private final MealService mealService;
    private final AiClient aiClient;
    private final int dailyLimit;

    private static final Logger log = LoggerFactory.getLogger(AssistantService.class);

    public AssistantService(ChatMessageRepository messages, PlanService planService,
                            ProfileService profileService, ShoppingService shoppingService,
                            CheckInService checkInService, MealService mealService, AiClient aiClient,
                            @Value("${ai.daily-limit:30}") int dailyLimit) {
        this.checkInService = checkInService;
        this.mealService = mealService;
        this.aiClient = aiClient;
        this.dailyLimit = dailyLimit;
        this.messages = messages;
        this.planService = planService;
        this.profileService = profileService;
        this.shoppingService = shoppingService;
    }

    /** 50 pesan terakhir, urut dari yang terlama. */
    @Transactional(readOnly = true)
    public List<ChatMessage> history(AppUser user) {
        List<ChatMessage> latest = new ArrayList<>(messages.findTop50ByUserOrderByIdDesc(user));
        Collections.reverse(latest);
        return latest;
    }

    /** Mode yang sedang aktif, untuk ditampilkan di layar. */
    public String modeLabel() {
        return aiClient.describe();
    }

    /**
     * Simpan pesan pengguna dan jawaban asisten. Memakai LLM jika diaktifkan; jika nonaktif, gagal,
     * batas harian tercapai, atau pesannya soal medis, dipakai asisten sederhana berbasis aturan.
     * Sengaja tidak transaksional supaya koneksi database tidak tertahan selama menunggu LLM.
     */
    public void send(AppUser user, String text) {
        String clean = text == null ? "" : text.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Pesan belum diisi.");
        }
        if (clean.length() > AssistantEngine.MAX_LENGTH) {
            throw new IllegalArgumentException("Pesan terlalu panjang (maksimal " + AssistantEngine.MAX_LENGTH + " karakter).");
        }
        long usedToday = messages.countByUserAndRoleAndCreatedAtAfter(user, ChatRole.USER, Instant.now().minus(Duration.ofHours(24)));
        List<ChatTurn> turns = recentTurns(user);
        messages.save(new ChatMessage(user, ChatRole.USER, clean, AssistantAction.NONE, null));
        turns.add(new ChatTurn("user", clean));

        AssistantEngine.Reply reply = null;
        if (aiClient.isEnabled() && !AssistantEngine.isMedical(clean)) {
            if (usedToday >= dailyLimit) {
                AssistantEngine.Reply simple = AssistantEngine.respond(clean, snapshotFor(user));
                reply = new AssistantEngine.Reply("Batas pesan AI harian tercapai, jadi aku jawab dengan mode sederhana.\n"
                        + simple.text(), simple.action(), simple.arg());
            } else {
                reply = aiClient.complete(AssistantPrompt.system(contextFor(user)), turns)
                        .map(AssistantEngine::fromLlm)
                        .orElse(null);
            }
        }
        if (reply == null) {
            reply = AssistantEngine.respond(clean, snapshotFor(user));
        }
        messages.save(new ChatMessage(user, ChatRole.ASSISTANT, reply.text(), reply.action(), reply.arg()));
    }

    /** Data akun ringkas agar asisten sederhana bisa menjawab personal (latihan, menu, skor, belanja). */
    private AssistantEngine.Snapshot snapshotFor(AppUser user) {
        try {
            LocalDate today = planService.today();
            String workout = checkInService.weekViews(user).stream()
                    .filter(e -> e.date().equals(today)).findFirst()
                    .map(e -> e.rest() ? "hari istirahat" : e.title() + " " + e.minutes() + " menit"
                            + (e.checkedStatus() == null ? " (belum check-in)" : " (sudah check-in)"))
                    .orElse(null);
            String meals = mealService.week(user).stream().filter(MealService.DayMeals::today).findFirst()
                    .map(d -> d.meals().stream().map(m -> m.type().getLabel() + ": " + m.recipe().name())
                            .collect(Collectors.joining("; ")))
                    .orElse(null);
            ProgressSummary summary = checkInService.summary(user);
            int remaining = ShoppingService.progress(shoppingService.current(user)).remaining();
            return new AssistantEngine.Snapshot(workout, meals, summary.scorePercent(), summary.streak(),
                    summary.doneThisWeek(), summary.plannedThisWeek(), remaining);
        } catch (Exception e) {
            log.warn("Ringkasan akun untuk asisten tidak tersedia: {}", e.getMessage());
            return null;
        }
    }

    /** Beberapa pesan terakhir sebagai konteks percakapan. */
    private List<ChatTurn> recentTurns(AppUser user) {
        List<ChatMessage> latest = new ArrayList<>(messages.findTop50ByUserOrderByIdDesc(user));
        Collections.reverse(latest);
        List<ChatTurn> turns = new ArrayList<>();
        int from = Math.max(0, latest.size() - 8);
        for (ChatMessage m : latest.subList(from, latest.size())) {
            turns.add(new ChatTurn(m.isUser() ? "user" : "assistant", m.getBody()));
        }
        return turns;
    }

    /** Ringkasan profil dan rencana minggu ini untuk LLM. Tidak berisi email atau data akun. */
    private String contextFor(AppUser user) {
        StringBuilder sb = new StringBuilder();
        try {
            ProfileForm f = profileService.formFor(user);
            sb.append("- Nama panggilan: ").append(user.getDisplayName()).append('\n');
            if (f.getGoal() != null) {
                sb.append("- Tujuan: ").append(f.getGoal().getLabel()).append('\n');
            }
            if (f.getActivityLevel() != null) {
                sb.append("- Tingkat aktivitas: ").append(f.getActivityLevel().getLabel()).append('\n');
            }
            sb.append("- Jadwal: ").append(f.getSessionsPerWeek()).append(" sesi/minggu, ")
                    .append(f.getMinutesPerSession()).append(" menit/sesi\n");
            sb.append("- Preferensi makan: ").append(f.getFoodPreferences().isEmpty() ? "tidak ada"
                    : f.getFoodPreferences().stream().map(p -> p.getLabel()).toList()).append('\n');
            sb.append("- Alat: ").append(f.getEquipment().isEmpty() ? "tidak ada"
                    : f.getEquipment().stream().map(e -> e.getLabel()).toList()).append('\n');
            sb.append("- Rencana minggu ini:\n");
            for (EntryView e : checkInService.weekViews(user)) {
                sb.append("  ").append(e.dayLabel()).append(": ")
                        .append(e.rest() ? "istirahat" : e.title() + " " + e.minutes() + " menit"
                                + (e.checkedStatus() == null ? " (belum check-in)" : " (" + e.checkedStatus().name() + ")"))
                        .append('\n');
            }
        } catch (Exception e) {
            log.warn("Konteks LLM tidak lengkap: {}", e.getMessage());
            sb.append("- Profil belum lengkap.\n");
        }
        return sb.toString();
    }

    /** Terapkan tindakan dari satu jawaban asisten. Mengembalikan kalimat konfirmasi. */
    @Transactional
    public String apply(AppUser user, Long messageId) {
        ChatMessage message = messages.findByIdAndUser(messageId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pesan tidak ditemukan."));
        if (!message.isActionable()) {
            throw new IllegalArgumentException("Jawaban ini tidak punya tindakan.");
        }
        if (message.isApplied()) {
            throw new IllegalArgumentException("Tindakan ini sudah diterapkan.");
        }
        String result = switch (message.getAction()) {
            case SET_MINUTES -> {
                int minutes = message.getActionArg() == null ? 20 : message.getActionArg();
                yield planService.setNextWorkoutMinutes(user, minutes)
                        .map(e -> "Latihan " + e.getTitle() + " diubah menjadi " + minutes + " menit.")
                        .orElse("Tidak ada latihan yang belum di-check-in untuk diubah minggu ini.");
            }
            case GO_VEGETARIAN -> {
                profileService.enableFoodPreference(user, FoodPreference.VEGETARIAN);
                yield "Preferensi vegetarian aktif. Menu dan daftar belanja sudah diperbarui.";
            }
            case BUILD_SHOPPING -> {
                shoppingService.regenerate(user);
                yield "Daftar belanja diperbarui dari menu minggu ini.";
            }
            case REGENERATE_MEALS -> {
                profileService.regeneratePlans(user, false, true, true);
                yield "Menu mulai hari ini disusun ulang. Daftar belanja ikut diperbarui.";
            }
            case REGENERATE_PLAN -> {
                int days = profileService.regeneratePlans(user, true, false, false).workoutDays();
                yield days > 0 ? "Rencana latihan disusun ulang mulai hari ini (" + days + " hari). "
                        + "Yang sudah di-check-in tidak berubah."
                        : "Tidak ada hari latihan yang bisa disusun ulang.";
            }
            case NONE -> "";
        };
        message.setApplied(true);
        return result;
    }

    @Transactional
    public void clear(AppUser user) {
        messages.deleteByUser(user);
    }
}