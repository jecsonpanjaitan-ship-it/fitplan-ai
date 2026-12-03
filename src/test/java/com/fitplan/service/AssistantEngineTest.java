package com.fitplan.service;

import com.fitplan.domain.AssistantAction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssistantEngineTest {

    @Test
    void bodyComplaintsGetSafeAdviceNotFallback() {
        assertTrue(AssistantEngine.respond("kaki saya sakit").text().contains("ramah sendi"));
        assertTrue(AssistantEngine.respond("pada saat olahraga kaki saya keram").text().contains("keram"));
        assertTrue(AssistantEngine.respond("sakit dada").text().contains("tenaga kesehatan"));
    }

    @Test
    void shortensWorkoutWhenMinutesMentioned() {
        AssistantEngine.Reply r = AssistantEngine.respond("Saya hanya punya 20 menit hari ini");
        assertEquals(AssistantAction.SET_MINUTES, r.action());
        assertEquals(20, r.arg());
    }

    @Test
    void clampsMinutes() {
        assertEquals(120, AssistantEngine.respond("latihan 500 menit").arg());
        assertEquals(10, AssistantEngine.respond("cuma 3 menit").arg());
    }

    @Test
    void vegetarianAndShoppingActions() {
        assertEquals(AssistantAction.GO_VEGETARIAN, AssistantEngine.respond("Buat menu tanpa daging").action());
        assertEquals(AssistantAction.BUILD_SHOPPING, AssistantEngine.respond("Buat daftar belanja").action());
    }

    @Test
    void medicalQuestionsAreRedirectedWithoutAction() {
        AssistantEngine.Reply r = AssistantEngine.respond("saya sakit dada saat olahraga");
        assertEquals(AssistantAction.NONE, r.action());
        assertTrue(r.text().contains("dokter"));
    }

    @Test
    void kneeGivesAdviceWithoutAction() {
        AssistantEngine.Reply r = AssistantEngine.respond("Lutut saya tidak nyaman");
        assertEquals(AssistantAction.NONE, r.action());
        assertTrue(r.text().contains("Glute bridge"));
    }

    @Test
    void unknownInputGetsHelpText() {
        AssistantEngine.Reply r = AssistantEngine.respond("asdfgh");
        assertEquals(AssistantAction.NONE, r.action());
        assertTrue(r.text().contains("belum paham"));
    }

    @Test
    void llmReplyActionTagIsParsedAndRemoved() {
        AssistantEngine.Reply r = AssistantEngine.fromLlm("Oke, kita singkatkan ya.\n[AKSI: SET_MINUTES 25]");
        assertEquals(AssistantAction.SET_MINUTES, r.action());
        assertEquals(25, r.arg());
        assertEquals("Oke, kita singkatkan ya.", r.text());
    }

    @Test
    void llmMinutesAreClamped() {
        assertEquals(120, AssistantEngine.fromLlm("ok [AKSI: SET_MINUTES 999]").arg());
    }

    @Test
    void llmReplyWithoutTagHasNoAction() {
        assertEquals(AssistantAction.NONE, AssistantEngine.fromLlm("Semangat ya!").action());
    }

    @Test
    void unknownTagIsIgnoredAndStaysAsText() {
        assertEquals(AssistantAction.NONE, AssistantEngine.fromLlm("[AKSI: HAPUS_AKUN]").action());
    }

    @Test
    void medicalDetection() {
        assertTrue(AssistantEngine.isMedical("saya sesak napas"));
        assertEquals(false, AssistantEngine.isMedical("buat menu tanpa daging"));
    }

    @Test
    void durationVariationsAreRecognised() {
        assertEquals(15, AssistantEngine.respond("gue cuma ada waktu 15 mnt").arg());
        assertEquals(30, AssistantEngine.respond("setengah jam aja").arg());
        assertEquals(60, AssistantEngine.respond("aku punya 1 jam").arg());
        assertEquals(20, AssistantEngine.respond("20 min doang").arg());
    }

    @Test
    void slangAndSynonymsForVegetarianAndShopping() {
        for (String s : new String[]{"gak makan daging", "nggak suka daging", "menu vegan", "mau menu sayur aja"}) {
            assertEquals(AssistantAction.GO_VEGETARIAN, AssistantEngine.respond(s).action(), s);
        }
        for (String s : new String[]{"buat daftar belanjaan", "bahan makanan minggu ini"}) {
            assertEquals(AssistantAction.BUILD_SHOPPING, AssistantEngine.respond(s).action(), s);
        }
    }

    @Test
    void commonTopicsAreAnsweredInsteadOfFallback() {
        for (String s : new String[]{"pengen kurus", "mau bulking", "aku pemula", "perlu pemanasan ga", "mager banget",
                "susah tidur", "makasih ya", "bisa apa aja", "skor konsistensi itu apa", "boleh libur ga",
                "minum air berapa banyak", "betis gue pegel", "bahu gue ngilu", "kaki kram banget"}) {
            assertTrue(!AssistantEngine.respond(s).text().contains("belum paham"), s);
        }
    }

    @Test
    void moreMedicalTermsAreRedirected() {
        for (String s : new String[]{"saya hamil boleh olahraga", "asam lambung naik", "minum obat", "sakit kepala"}) {
            assertTrue(AssistantEngine.respond(s).text().contains("tenaga kesehatan"), s);
            assertTrue(AssistantEngine.isMedical(s), s);
        }
    }

    @Test
    void bodyPartWithoutPainIsNotAComplaint() {
        assertTrue(AssistantEngine.respond("kaki saya kuat").text().contains("belum paham"));
    }

    private static final AssistantEngine.Snapshot SNAP = new AssistantEngine.Snapshot(
            "Full Body 25 menit (belum check-in)", "Sarapan: Oatmeal", 72, 4, 2, 3, 5);

    @Test
    void personalAnswersUseAccountSnapshot() {
        assertTrue(AssistantEngine.respond("latihan hari ini apa", SNAP).text().contains("Full Body 25 menit"));
        assertTrue(AssistantEngine.respond("menu hari ini", SNAP).text().contains("Oatmeal"));
        assertTrue(AssistantEngine.respond("berapa skor saya", SNAP).text().contains("72%"));
        assertTrue(AssistantEngine.respond("sisa belanja berapa", SNAP).text().contains("5 barang"));
    }

    @Test
    void personalAnswersFallBackWithoutSnapshot() {
        assertTrue(AssistantEngine.respond("latihan hari ini apa").text().contains("halaman Rencana"));
    }

    @Test
    void newActionsAreProposed() {
        assertEquals(AssistantAction.REGENERATE_MEALS, AssistantEngine.respond("menu bosan").action());
        assertEquals(AssistantAction.REGENERATE_PLAN, AssistantEngine.respond("susun ulang rencana latihan").action());
        assertEquals(AssistantAction.REGENERATE_MEALS, AssistantEngine.fromLlm("Oke [AKSI: REGENERATE_MEALS]").action());
    }

    @Test
    void minutesStillWinOverTodayWorkoutPhrase() {
        assertEquals(AssistantAction.SET_MINUTES, AssistantEngine.respond("hanya punya 20 menit hari ini").action());
    }

    @Test
    void calculatorsAndExerciseTopics() {
        assertTrue(AssistantEngine.respond("tinggi 165 berat 60").text().contains("22,0"));
        assertTrue(AssistantEngine.respond("minum air berapa kalau berat 60").text().contains("2,1 liter"));
        assertTrue(AssistantEngine.respond("latihan perut dong").text().contains("Plank"));
        assertTrue(AssistantEngine.respond("latihan di rumah tanpa alat").text().contains("Squat"));
        assertTrue(AssistantEngine.respond("makan apa setelah olahraga").text().contains("karbohidrat"));
    }
}