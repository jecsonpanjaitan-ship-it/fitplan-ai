package com.fitplan.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Klien LLM. Mendukung dua format: {@code anthropic} (Messages API) dan {@code openai} (Chat Completions,
 * dipakai juga oleh banyak penyedia lain). Nonaktif jika {@code ai.provider} atau {@code ai.api-key} kosong.
 * Kunci hanya dibaca dari konfigurasi dan tidak pernah dicatat di log.
 */
@Component
public class AiClient {

    private static final Logger log = LoggerFactory.getLogger(AiClient.class);

    private final String provider;
    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final RestClient http;

    public AiClient(@Value("${ai.provider:}") String provider,
                    @Value("${ai.api-key:}") String apiKey,
                    @Value("${ai.base-url:}") String baseUrl,
                    @Value("${ai.model:}") String model,
                    @Value("${ai.timeout-seconds:20}") int timeoutSeconds) {
        this.provider = provider == null ? "" : provider.trim().toLowerCase(Locale.ROOT);
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        boolean anthropic = "anthropic".equals(this.provider);
        String defaultBase = anthropic ? "https://api.anthropic.com" : "https://api.openai.com/v1";
        String base = baseUrl == null || baseUrl.isBlank() ? defaultBase : baseUrl.trim();
        this.baseUrl = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        String defaultModel = anthropic ? "claude-haiku-5-5" : "gpt-4o-mini";
        this.model = model == null || model.isBlank() ? defaultModel : model.trim();

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(Math.max(5, timeoutSeconds)));
        this.http = RestClient.builder().requestFactory(factory).build();
    }

    public boolean isEnabled() {
        return !apiKey.isEmpty() && ("anthropic".equals(provider) || "openai".equals(provider));
    }

    /** Nama mode untuk ditampilkan di layar (tanpa data rahasia). */
    public String describe() {
        return isEnabled() ? "Mode AI · " + model : "Mode sederhana";
    }

    /** Minta jawaban LLM. Mengembalikan kosong jika nonaktif atau gagal, sehingga pemanggil bisa memakai cadangan. */
    public Optional<String> complete(String system, List<ChatTurn> history) {
        if (!isEnabled()) {
            return Optional.empty();
        }
        List<ChatTurn> turns = ChatTurn.normalize(history);
        if (turns.isEmpty()) {
            return Optional.empty();
        }
        try {
            String text = "anthropic".equals(provider) ? callAnthropic(system, turns) : callOpenAi(system, turns);
            return text == null || text.isBlank() ? Optional.empty() : Optional.of(text.trim());
        } catch (Exception e) {
            log.warn("Panggilan LLM gagal ({}): {}", provider, e.getMessage());
            return Optional.empty();
        }
    }

    private String callAnthropic(String system, List<ChatTurn> turns) {
        Map<String, Object> body = Map.of(
                "model", model,
                "max_tokens", 600,
                "system", system,
                "messages", turns.stream().map(t -> Map.of("role", t.role(), "content", t.content())).toList());
        JsonNode res = http.post()
                .uri(baseUrl + "/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class);
        return res == null ? null : res.path("content").path(0).path("text").asText("");
    }

    private String callOpenAi(String system, List<ChatTurn> turns) {
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", system));
        for (ChatTurn t : turns) {
            messages.add(Map.of("role", t.role(), "content", t.content()));
        }
        Map<String, Object> body = Map.of("model", model, "messages", messages);
        JsonNode res = http.post()
                .uri(baseUrl + "/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class);
        return res == null ? null : res.path("choices").path(0).path("message").path("content").asText("");
    }
}
