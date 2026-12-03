package com.fitplan.service;

import java.util.ArrayList;
import java.util.List;

/** Satu giliran percakapan yang dikirim ke LLM. {@code role} adalah "user" atau "assistant". */
public record ChatTurn(String role, String content) {

    /**
     * Rapikan riwayat agar diterima semua penyedia: mulai dari giliran pengguna, dan peran yang
     * berurutan digabung (Anthropic mewajibkan peran bergantian).
     */
    public static List<ChatTurn> normalize(List<ChatTurn> turns) {
        List<ChatTurn> result = new ArrayList<>();
        for (ChatTurn t : turns) {
            if (t.content() == null || t.content().isBlank()) {
                continue;
            }
            if (result.isEmpty() && !"user".equals(t.role())) {
                continue;
            }
            int last = result.size() - 1;
            if (last >= 0 && result.get(last).role().equals(t.role())) {
                result.set(last, new ChatTurn(t.role(), result.get(last).content() + "\n" + t.content()));
            } else {
                result.add(t);
            }
        }
        return result;
    }
}
