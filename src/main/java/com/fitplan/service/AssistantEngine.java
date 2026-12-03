package com.fitplan.service;

import com.fitplan.domain.AssistantAction;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Asisten sederhana berbasis aturan (tanpa model AI luar). Pesan dinormalkan (huruf kecil, tanda baca dibuang,
 * singkatan dan bahasa sehari-hari diseragamkan), lalu dicocokkan dengan kelompok kata kunci per maksud.
 * Pertanyaan medis tidak dijawab, hanya diarahkan ke tenaga kesehatan.
 * Bisa diganti implementasi lain (mis. memanggil model AI) tanpa mengubah bagian lain.
 */
public final class AssistantEngine {

    public static final int MAX_LENGTH = 500;

    /** Jawaban asisten. {@code action} NONE berarti tidak ada tombol terapkan. */
    public record Reply(String text, AssistantAction action, Integer arg) {
        static Reply text(String text) {
            return new Reply(text, AssistantAction.NONE, null);
        }
    }

    /** Ringkasan data akun untuk jawaban yang personal. Semua isian boleh null jika datanya tidak tersedia. */
    public record Snapshot(String todayWorkout, String todayMeals, Integer scorePercent, Integer streak,
                           Integer doneThisWeek, Integer plannedThisWeek, Integer shoppingRemaining) {
    }

    public static final List<String> SUGGESTIONS = List.of(
            "Saya hanya punya 20 menit hari ini",
            "Buat menu tanpa daging",
            "Buat daftar belanja untuk minggu ini",
            "Lutut saya tidak nyaman");

    // ---- Normalisasi: variasi penulisan diseragamkan sebelum dicocokkan ----
    private static final Map<String, String> SLANG = Map.ofEntries(
            Map.entry("gak", "tidak"), Map.entry("ga", "tidak"), Map.entry("nggak", "tidak"),
            Map.entry("ngga", "tidak"), Map.entry("enggak", "tidak"), Map.entry("engga", "tidak"),
            Map.entry("tdk", "tidak"), Map.entry("yg", "yang"), Map.entry("dgn", "dengan"),
            Map.entry("bgt", "banget"), Map.entry("mnt", "menit"), Map.entry("min", "menit"),
            Map.entry("udah", "sudah"), Map.entry("pengen", "ingin"), Map.entry("pgn", "ingin"),
            Map.entry("mau", "ingin"), Map.entry("lg", "lagi"), Map.entry("krn", "karena"),
            Map.entry("bantuin", "bantu"), Map.entry("tolong", "bantu"), Map.entry("makasih", "terima kasih"),
            Map.entry("thanks", "terima kasih"), Map.entry("thx", "terima kasih"),
            Map.entry("kram", "keram"), Map.entry("males", "malas"), Map.entry("workout", "latihan"),
            Map.entry("olahraga", "latihan"), Map.entry("gym", "latihan"));

    private static final Pattern MINUTES = Pattern.compile("(\\d{1,3})\\s*menit");
    private static final Pattern HOURS = Pattern.compile("(\\d{1,2})\\s*jam");

    // ---- Kata kunci per maksud ----
    private static final List<String> MEDICAL = List.of("sakit dada", "nyeri dada", "sesak", "pingsan", "pusing",
            "hamil", "kehamilan", "menyusui", "diabetes", "gula darah", "jantung", "tekanan darah", "hipertensi",
            "kolesterol", "stroke", "asma", "maag", "asam lambung", "vertigo", "mual", "muntah", "pendarahan",
            "migrain", "obat", "operasi", "demam", "cedera parah", "patah", "darah", "diagnosis", "penyakit",
            "sakit kepala", "bengkak", "terkilir", "kesemutan", "mati rasa");
    private static final List<String> CRAMP = List.of("keram", "kejang otot");
    private static final List<String> PAIN = List.of("sakit", "nyeri", "ngilu", "linu", "pegal", "perih",
            "tidak nyaman", "cedera", "tegang", "kaku", "pegel");
    /** Bagian tubuh yang sudah cukup jelas sebagai keluhan walau tanpa kata sakit. Kata sakit/nyeri sendiri sudah cukup (PAIN). */
    private static final List<String> JOINT_STRONG = List.of("lutut", "sendi", "punggung", "pinggang", "engkel");
    private static final List<String> VEGETARIAN = List.of("tanpa daging", "vegetarian", "vegan", "nabati",
            "tidak makan daging", "tidak suka daging", "tidak ingin daging", "bebas daging", "menu sayur",
            "tidak makan ayam", "tidak makan sapi");
    private static final List<String> SHOPPING = List.of("belanja", "belanjaan", "groceries", "bahan makanan",
            "beli bahan", "daftar bahan", "bahan masak");
    private static final List<String> WEIGHT_LOSS = List.of("turun berat", "menurunkan berat", "kurus", "kurusin",
            "bakar lemak", "membakar lemak", "perut buncit", "langsing", "diet");
    private static final List<String> MUSCLE = List.of("massa otot", "membentuk otot", "bentuk otot", "bulking",
            "kekar", "six pack", "sixpack", "badan besar", "menambah otot", "tambah otot");
    private static final List<String> BEGINNER = List.of("pemula", "baru mulai", "mulai dari mana", "belum pernah",
            "dari nol", "newbie");
    private static final List<String> WARMUP = List.of("pemanasan", "peregangan", "stretching", "pendinginan",
            "cooling down", "warm up", "warmup");
    private static final List<String> WATER = List.of("minum", "air putih", "dehidrasi", "haus", "hidrasi");
    private static final List<String> REST = List.of("istirahat", "rest day", "libur", "recovery", "pemulihan",
            "boleh libur", "hari libur");
    private static final List<String> SCHEDULE = List.of("jadwal", "rencana", "hari ini apa", "besok apa", "latihan apa",
            "program");
    private static final List<String> PROGRESS = List.of("skor", "konsistensi", "streak", "progres", "progress",
            "perkembangan", "check in", "checkin");
    private static final List<String> MENU = List.of("menu", "makan", "kalori", "protein", "karbohidrat",
            "sarapan", "makan siang", "makan malam", "camilan", "resep");
    private static final List<String> MOTIVATION = List.of("malas", "mager", "semangat", "motivasi", "bosan",
            "capek", "lelah", "jenuh", "menyerah", "putus asa", "stres", "stress", "tidak mood", "tidak ada waktu",
            "sibuk");
    private static final List<String> SLEEP = List.of("tidur", "begadang", "insomnia", "ngantuk", "mengantuk");
    private static final List<String> THANKS = List.of("terima kasih", "oke", "ok", "sip", "mantap", "keren", "bagus");
    private static final List<String> BYE = List.of("dadah", "sampai jumpa", "bye", "sampai nanti");
    private static final List<String> HELP = List.of("bantu", "bisa apa", "fitur", "cara pakai", "bagaimana cara",
            "apa saja", "help", "bantuan");
    private static final List<String> GREETING = List.of("halo", "hai", "hi", "hello", "hey", "selamat pagi", "selamat siang", "selamat malam", "selamat sore", "assalamualaikum", "permisi");

    private static final List<String> TODAY_WORKOUT = List.of("latihan hari ini", "hari ini latihan", "latihan apa",
            "latihan besok", "besok latihan", "latihan sekarang");
    private static final List<String> TODAY_MEALS = List.of("menu hari ini", "makan apa", "hari ini makan",
            "sarapan apa", "makan siang apa", "makan malam apa", "menu sekarang");
    private static final List<String> SCORE = List.of("skor saya", "skorku", "berapa skor", "streak saya",
            "streakku", "progres saya", "progresku", "perkembangan saya", "sudah berapa kali latihan", "berapa kali latihan");
    private static final List<String> SHOPPING_STATUS = List.of("sisa belanja", "belum dibeli", "belum dicentang",
            "yang belum dibeli", "berapa item", "apa yang harus dibeli", "sudah dibeli");
    private static final List<String> REGEN_PLAN = List.of("susun ulang rencana", "rencana baru", "buat ulang rencana",
            "perbarui rencana", "acak ulang latihan", "ganti rencana latihan", "ubah rencana latihan");
    private static final List<String> REGEN_MEALS = List.of("ganti semua menu", "acak ulang menu", "menu baru",
            "menu bosan", "menu membosankan", "ganti menu minggu ini", "variasi menu", "susun ulang menu", "menu lain");
    private static final List<String> BMI = List.of("bmi", "imt", "indeks massa tubuh", "berat badan ideal");
    private static final List<String> CORE = List.of("latihan perut", "core", "abs", "plank", "perut rata");
    private static final List<String> LEGS = List.of("latihan kaki", "latihan paha", "squat", "bokong", "glute", "lunge");
    private static final List<String> UPPER = List.of("latihan lengan", "latihan dada", "latihan bahu", "push up",
            "pushup", "bicep", "tricep", "latihan tangan");
    private static final List<String> CARDIO = List.of("kardio", "cardio", "lari", "jogging", "jalan kaki", "sepeda",
            "bersepeda", "lompat tali", "hiit");
    private static final List<String> HOME = List.of("di rumah", "tanpa alat", "tidak ada alat", "kamar kos", "di kos");
    private static final List<String> YOGA = List.of("yoga", "pilates", "fleksibilitas", "lentur");
    private static final List<String> BEFORE_AFTER = List.of("sebelum latihan", "setelah latihan", "sesudah latihan",
            "pasca latihan");
    private static final List<String> EAT_WORDS = List.of("makan", "minum", "camilan", "menu", "konsumsi", "sarapan");
    private static final Pattern HEIGHT = Pattern.compile("tinggi\\D{0,12}(\\d{2,3})");
    private static final Pattern WEIGHT = Pattern.compile("berat\\D{0,12}(\\d{2,3})");

    private static final String[] MOTIVATION_REPLIES = {
            "Wajar kalau ada hari yang terasa berat. Coba versi kecil dulu: 10 menit saja, dan kalau sudah mulai biasanya jadi lanjut. Hari ini selesai sebagian pun tetap dihitung.",
            "Tidak harus sempurna. Satu sesi pendek hari ini lebih baik daripada menunggu semangat datang sendiri.",
            "Kalau berat, kecilkan targetnya: pakai sepatu, lakukan pemanasan 5 menit, lalu putuskan mau lanjut atau tidak.",
            "Kemajuan itu dibangun dari hari-hari biasa. Hari ini cukup lakukan yang bisa kamu lakukan, itu sudah dihitung.",
            "Istirahat sehari tidak merusak progresmu. Besok kembali lagi dengan sesi ringan ya."};
    private static final String[] GREETING_REPLIES = {
            "Halo! Aku bisa bantu menyesuaikan durasi latihan, membuat menu tanpa daging, atau menyusun daftar belanja. Coba salah satu saran di bawah.",
            "Hai! Mau cek latihan hari ini, menu, atau skor konsistensimu? Tinggal tanya.",
            "Halo, senang ketemu lagi! Ada yang mau disesuaikan di rencana latihan atau menu hari ini?"};
    private static final String[] THANKS_REPLIES = {
            "Sama-sama! Semangat terus latihannya.", "Siap! Kabari aku kalau ada yang mau disesuaikan.",
            "Senang bisa bantu. Jangan lupa check-in hari ini ya."};
    private static final String[] FALLBACK_REPLIES = {
            "Maaf, aku belum paham maksudnya. Aku bisa bantu: mengubah durasi latihan (mis. \"hanya punya 20 menit\"), menu tanpa daging, daftar belanja, atau saran gerakan ramah sendi.",
            "Hmm, itu belum bisa kujawab di mode sederhana. Coba tanya soal latihan hari ini, menu hari ini, skor, BMI, pemanasan, atau tips latihan di rumah.",
            "Aku belum mengerti pertanyaan itu. Kamu bisa ketik \"bantuan\" untuk melihat apa saja yang bisa kubantu."};

    private AssistantEngine() {
    }

    private static final Pattern ACTION_TAG = Pattern.compile(
            "\\[AKSI:\\s*(SET_MINUTES|GO_VEGETARIAN|BUILD_SHOPPING|REGENERATE_MEALS|REGENERATE_PLAN)(?:\\s+(\\d{1,3}))?\\s*\\]");

    /** Seragamkan huruf, tanda baca, dan singkatan agar variasi penulisan tetap dikenali. */
    static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String lower = input.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}\\s]", " ");
        StringBuilder out = new StringBuilder();
        for (String word : lower.trim().split("\\s+")) {
            if (word.isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(SLANG.getOrDefault(word, word));
        }
        return out.toString();
    }

    /** Apakah pesan menyangkut kondisi medis. Pesan seperti ini tidak dikirim ke LLM. */
    public static boolean isMedical(String input) {
        return containsAny(normalize(input), MEDICAL);
    }

    /** Ubah teks jawaban LLM menjadi {@link Reply}: ambil penanda aksi (jika ada) dan buang dari teks. */
    public static Reply fromLlm(String raw) {
        String text = raw == null ? "" : raw.trim();
        Matcher m = ACTION_TAG.matcher(text);
        AssistantAction action = AssistantAction.NONE;
        Integer arg = null;
        if (m.find()) {
            action = AssistantAction.valueOf(m.group(1));
            if (action == AssistantAction.SET_MINUTES) {
                int minutes = m.group(2) == null ? 20 : Integer.parseInt(m.group(2));
                arg = Math.max(10, Math.min(120, minutes));
            }
        }
        text = ACTION_TAG.matcher(text).replaceAll("").trim();
        if (text.length() > 1800) {
            text = text.substring(0, 1800) + "…";
        }
        if (text.isEmpty()) {
            return respond("");
        }
        return new Reply(text, action, arg);
    }

    public static Reply respond(String input) {
        return respond(input, null);
    }

    private static String pick(String text, String[] options) {
        return options[Math.floorMod(text.hashCode(), options.length)];
    }

    private static boolean has(Object o) {
        return o != null;
    }

    public static Reply respond(String input, Snapshot snap) {
        String text = normalize(input);
        if (text.isEmpty()) {
            return Reply.text("Tulis pertanyaanmu dulu ya.");
        }

        if (containsAny(text, MEDICAL)) {
            return Reply.text("Untuk hal yang berkaitan dengan kondisi kesehatan atau obat, aku tidak bisa memberi saran "
                    + "karena itu perlu pemeriksaan langsung. Sebaiknya konsultasikan dengan dokter atau tenaga kesehatan. "
                    + "Kalau gejalanya berat atau mendadak, segera cari bantuan medis.\n"
                    + "Aku tetap bisa bantu menyesuaikan durasi latihan atau menu yang ringan.");
        }
        if (containsAny(text, CRAMP)) {
            return Reply.text("Kalau otot keram saat berolahraga, coba ini dulu:\n"
                    + "• Hentikan gerakan dan duduk atau berdiri dengan tenang\n"
                    + "• Regangkan perlahan otot yang keram (mis. betis: tarik ujung kaki ke arah badan)\n"
                    + "• Pijat lembut dan minum air putih\n"
                    + "Lain kali pemanasan 5 menit, cukupi minum, dan kurangi intensitas. "
                    + "Kalau sering berulang atau sangat sakit, periksakan ke tenaga kesehatan.");
        }
        if (containsAny(text, JOINT_STRONG) || containsAny(text, PAIN)) {
            return Reply.text("Tidak apa-apa, kita pilih gerakan yang ramah sendi:\n"
                    + "• Glute bridge 3 x 12\n"
                    + "• Duduk-berdiri dari kursi 3 x 10\n"
                    + "• Wall sit ringan 3 x 30 detik\n"
                    + "• Calf raise 3 x 15\n"
                    + "Hindari menekuk lutut terlalu dalam dan hentikan gerakan jika terasa tidak nyaman. "
                    + "Kalau nyerinya berlanjut, sebaiknya periksakan ke tenaga kesehatan.");
        }
        if (containsAny(text, VEGETARIAN)) {
            return new Reply("Siap! Aku bisa mengaktifkan preferensi vegetarian dan menyusun ulang menu mulai hari ini. "
                    + "Daftar belanja ikut diperbarui.", AssistantAction.GO_VEGETARIAN, null);
        }
        if (containsAny(text, SHOPPING_STATUS)) {
            return Reply.text(snap != null && has(snap.shoppingRemaining())
                    ? (snap.shoppingRemaining() == 0 ? "Semua barang di daftar belanja minggu ini sudah dibeli."
                    : "Masih ada " + snap.shoppingRemaining() + " barang yang belum dibeli. Lihat detailnya di halaman Daftar Belanja.")
                    : "Status belanja ada di halaman Daftar Belanja: barang yang sudah dicentang dan yang tersisa.");
        }
        if (containsAny(text, SHOPPING)) {
            return new Reply("Aku susun daftar belanja dari menu minggu ini. Barang yang sudah kamu tambahkan sendiri tetap ada.",
                    AssistantAction.BUILD_SHOPPING, null);
        }
        if (containsAny(text, BMI) || (HEIGHT.matcher(text).find() && WEIGHT.matcher(text).find())) {
            return bmiReply(text);
        }
        if (containsAny(text, REGEN_PLAN)) {
            return new Reply("Aku bisa menyusun ulang rencana latihan mulai hari ini sesuai profilmu. "
                    + "Latihan yang sudah lewat atau sudah di-check-in tidak diubah.", AssistantAction.REGENERATE_PLAN, null);
        }
        if (containsAny(text, REGEN_MEALS)) {
            return new Reply("Bosan dengan menunya? Aku bisa menyusun ulang menu mulai hari ini dengan variasi baru "
                    + "sesuai preferensimu. Daftar belanja ikut diperbarui.", AssistantAction.REGENERATE_MEALS, null);
        }
        Integer minutes = parseMinutes(text);
        if (minutes != null) {
            return new Reply("Oke, aku ubah durasi latihan terdekat yang belum di-check-in menjadi " + minutes
                    + " menit. Lebih singkat tetap berarti, yang penting konsisten.", AssistantAction.SET_MINUTES, minutes);
        }
        if (containsAny(text, TODAY_WORKOUT)) {
            return Reply.text(snap != null && snap.todayWorkout() != null
                    ? "Latihan hari ini: " + snap.todayWorkout() + ". Detailnya ada di halaman Rencana."
                    : "Jadwal latihan hari ini ada di halaman Rencana.");
        }
        if (containsAny(text, TODAY_MEALS) && !containsAny(text, BEFORE_AFTER)) {
            return Reply.text(snap != null && snap.todayMeals() != null
                    ? "Menu hari ini: " + snap.todayMeals() + ". Mau ganti salah satunya? Buka halaman Pola Makan."
                    : "Menu hari ini ada di halaman Pola Makan.");
        }
        if (containsAny(text, SCORE)) {
            if (snap != null && has(snap.scorePercent())) {
                return Reply.text("Skor konsistensimu " + snap.scorePercent() + "%, streak " + snap.streak()
                        + " hari. Minggu ini kamu menyelesaikan " + snap.doneThisWeek() + " dari " + snap.plannedThisWeek()
                        + " sesi.");
            }
            return Reply.text("Skor dan streakmu ada di halaman Progres.");
        }
        if (containsAny(text, CORE)) {
            return Reply.text("Latihan inti (perut dan core) yang aman untuk dimulai:\n"
                    + "• Plank 3 x 20-30 detik\n• Dead bug 3 x 10\n• Bird dog 3 x 10 per sisi\n• Crunch pelan 3 x 12\n"
                    + "Jaga napas, jangan menahan, dan hentikan jika punggung terasa tidak nyaman.");
        }
        if (containsAny(text, LEGS)) {
            return Reply.text("Latihan tubuh bagian bawah:\n"
                    + "• Squat 3 x 12\n• Lunge bergantian 3 x 10 per kaki\n• Glute bridge 3 x 15\n• Calf raise 3 x 15\n"
                    + "Turunkan beban atau kurangi kedalaman jika lutut terasa tidak nyaman.");
        }
        if (containsAny(text, UPPER)) {
            return Reply.text("Latihan tubuh bagian atas:\n"
                    + "• Push-up (boleh dengan lutut) 3 x 8-12\n• Pike push-up untuk bahu 3 x 8\n"
                    + "• Superman untuk punggung 3 x 12\n• Dip kursi untuk lengan belakang 3 x 10");
        }
        if (containsAny(text, CARDIO)) {
            return Reply.text("Kardio yang bisa dipilih sesuai levelmu:\n"
                    + "• Pemula: jalan cepat 20-30 menit\n• Menengah: jogging ringan selang-seling jalan\n"
                    + "• Singkat: HIIT 15 menit (30 detik kerja, 30 detik istirahat)\n"
                    + "Mulai dari intensitas yang masih nyaman untuk bicara.");
        }
        if (containsAny(text, HOME)) {
            return Reply.text("Latihan di rumah tanpa alat:\n"
                    + "• Squat, lunge, dan glute bridge untuk kaki\n• Push-up dan plank untuk tubuh atas dan core\n"
                    + "• Jumping jack atau high knees untuk kardio\n"
                    + "Ulangi 3 putaran, istirahat 30-60 detik antar gerakan.");
        }
        if (containsAny(text, YOGA)) {
            return Reply.text("Gerakan ringan untuk kelenturan:\n"
                    + "• Cat-cow 10 kali\n• Child's pose 30 detik\n• Downward dog 30 detik\n• Peregangan paha belakang 30 detik per sisi\n"
                    + "Tahan tanpa memaksa, napas tetap tenang.");
        }
        if (containsAny(text, BEFORE_AFTER) && containsAny(text, EAT_WORDS)) {
            return Reply.text("Soal makan di sekitar latihan:\n"
                    + "• Sebelum (1-2 jam): karbohidrat ringan seperti pisang atau roti, jangan terlalu kenyang\n"
                    + "• Sesudah (dalam 1-2 jam): protein plus karbohidrat, mis. telur dan nasi, atau tempe dan sayur\n"
                    + "• Minum air sebelum, saat, dan sesudah latihan");
        }
        if (containsAny(text, WARMUP)) {
            return Reply.text("Pemanasan 5 menit sebelum latihan membantu tubuh siap:\n"
                    + "• Jalan di tempat atau jumping jack ringan 2 menit\n"
                    + "• Putar bahu, pinggul, dan pergelangan masing-masing 10 kali\n"
                    + "Setelah latihan, lakukan pendinginan 3-5 menit: jalan pelan lalu regangkan otot besar 20-30 detik per sisi.");
        }
        if (containsAny(text, WEIGHT_LOSS)) {
            return Reply.text("Untuk menurunkan berat badan secara sehat:\n"
                    + "• Latihan teratur 3-4 kali seminggu, tambah jalan kaki harian\n"
                    + "• Kurangi minuman manis dan gorengan, perbanyak sayur dan protein\n"
                    + "• Targetkan turun perlahan (sekitar 0,25-0,5 kg per minggu), hindari diet ekstrem\n"
                    + "Menu mingguanmu ada di halaman Pola Makan.");
        }
        if (containsAny(text, MUSCLE)) {
            return Reply.text("Untuk membangun otot:\n"
                    + "• Latih tiap kelompok otot 2 kali seminggu, naikkan beban atau ulangan bertahap\n"
                    + "• Cukupi protein (telur, ayam, ikan, tempe, tahu) dan kalori\n"
                    + "• Tidur 7-9 jam dan beri jeda istirahat antar sesi");
        }
        if (containsAny(text, BEGINNER)) {
            return Reply.text("Untuk pemula, mulai ringan saja:\n"
                    + "• 2-3 hari seminggu, 15-20 menit per sesi\n"
                    + "• Fokus pada gerakan dasar: squat, push-up lutut, plank, jalan cepat\n"
                    + "• Naikkan durasi sedikit demi sedikit, yang penting konsisten\n"
                    + "Rencana mingguanmu sudah disesuaikan di halaman Rencana.");
        }
        if (containsAny(text, WATER) && WEIGHT.matcher(text).find()) {
            Matcher w = WEIGHT.matcher(text);
            w.find();
            int kg = Integer.parseInt(w.group(1));
            if (kg >= 25 && kg <= 300) {
                return Reply.text(String.format(Locale.ROOT, "Perkiraan kebutuhan air putihmu sekitar %.1f liter per hari "
                                + "(berat %d kg x 35 ml). Tambah saat banyak berkeringat atau cuaca panas.", kg * 0.035, kg)
                        .replace('.', ','));
            }
        }
        if (containsAny(text, WATER)) {
            return Reply.text("Minum air putih secara teratur sepanjang hari, kira-kira 8 gelas atau lebih saat banyak berkeringat. "
                    + "Minum sedikit-sedikit sebelum, saat, dan setelah latihan.");
        }
        if (containsAny(text, REST)) {
            return Reply.text("Hari istirahat itu penting untuk pemulihan otot. Kamu bisa libur 1-2 hari seminggu, "
                    + "atau lakukan aktivitas ringan seperti jalan santai atau peregangan.");
        }
        if (containsAny(text, PROGRESS)) {
            return Reply.text("Skor konsistensi dihitung dari check-in 28 hari terakhir: Selesai = 1, Sebagian = 0,5, "
                    + "Terlewat = 0. Skor 80% ke atas berarti Konsisten. Lihat detailnya di halaman Progres.");
        }
        if (containsAny(text, SCHEDULE)) {
            return Reply.text("Jadwal latihan Senin sampai Minggu ada di halaman Rencana. "
                    + "Kalau waktumu berubah, bilang saja, misalnya \"hanya punya 20 menit\".");
        }
        if (containsAny(text, MOTIVATION)) {
            return Reply.text(pick(text, MOTIVATION_REPLIES));
        }
        if (containsAny(text, SLEEP)) {
            return Reply.text("Tidur 7–9 jam membantu pemulihan. Beberapa kebiasaan yang bisa dicoba:\n"
                    + "• Tidur dan bangun di jam yang sama\n"
                    + "• Kurangi layar 30 menit sebelum tidur\n"
                    + "• Hindari kafein di sore hari");
        }
        if (containsAny(text, MENU)) {
            return Reply.text("Menu harianmu ada di halaman Pola Makan, dan kamu bisa mengganti satu menu dengan tombol "
                    + "\"Ganti menu\". Mau menu tanpa daging atau daftar belanja? Tinggal bilang.");
        }
        if (containsAny(text, THANKS)) {
            return Reply.text(pick(text, THANKS_REPLIES));
        }
        if (containsAny(text, BYE)) {
            return Reply.text("Sampai jumpa! Jangan lupa check-in latihanmu hari ini.");
        }
        if (containsAny(text, GREETING)) {
            return Reply.text(pick(text, GREETING_REPLIES));
        }
        if (containsAny(text, HELP)) {
            return Reply.text("Aku bisa bantu:\n"
                    + "• Mengubah durasi latihan (mis. \"hanya punya 20 menit\")\n"
                    + "• Menu tanpa daging dan daftar belanja\n"
                    + "• Saran gerakan ramah sendi, pemanasan, tidur, dan motivasi\n"
                    + "Untuk pertanyaan yang lebih luas, aktifkan mode AI di pengaturan server.");
        }
        return Reply.text(pick(text, FALLBACK_REPLIES));
    }

    /** Apakah jawaban ini jawaban cadangan "belum paham" (dipakai tes agar tidak bergantung pada kalimat tertentu). */
    static boolean isFallback(Reply reply) {
        return reply != null && List.of(FALLBACK_REPLIES).contains(reply.text());
    }

    private static Reply bmiReply(String text) {
        Matcher h = HEIGHT.matcher(text);
        Matcher w = WEIGHT.matcher(text);
        if (h.find() && w.find()) {
            int cm = Integer.parseInt(h.group(1));
            int kg = Integer.parseInt(w.group(1));
            if (cm >= 100 && cm <= 250 && kg >= 25 && kg <= 300) {
                double m = cm / 100.0;
                double bmi = kg / (m * m);
                String category = bmi < 18.5 ? "di bawah normal" : bmi < 25 ? "normal"
                        : bmi < 30 ? "di atas normal" : "tinggi";
                return Reply.text(String.format(Locale.ROOT, "BMI-mu sekitar %.1f (%s). Ini hanya gambaran kasar dan bukan diagnosis; "
                                + "komposisi tubuh tiap orang berbeda. Untuk penilaian yang tepat, konsultasikan dengan tenaga kesehatan.",
                        bmi, category).replace("BMI-mu sekitar " + String.format(Locale.ROOT, "%.1f", bmi),
                        "BMI-mu sekitar " + String.format(Locale.ROOT, "%.1f", bmi).replace('.', ',')));
            }
        }
        return Reply.text("Untuk menghitung BMI, tulis tinggi dan berat badanmu, misalnya: \"tinggi 165 berat 60\".");
    }

    /** Durasi dalam menit dari "20 menit", "1 jam", "setengah jam", atau "sejam". Null jika tidak ada. */
    private static Integer parseMinutes(String text) {
        Matcher m = MINUTES.matcher(text);
        if (m.find()) {
            return clamp(Integer.parseInt(m.group(1)));
        }
        if (text.contains("setengah jam")) {
            return 30;
        }
        if (text.contains("sejam")) {
            return 60;
        }
        Matcher h = HOURS.matcher(text);
        if (h.find()) {
            return clamp(Integer.parseInt(h.group(1)) * 60);
        }
        return null;
    }

    private static int clamp(int minutes) {
        return Math.max(10, Math.min(120, minutes));
    }

    private static boolean containsAny(String text, List<String> keywords) {
        for (String k : keywords) {
            if (Pattern.compile("\\b" + Pattern.quote(k) + "\\b").matcher(text).find()) {
                return true;
            }
        }
        return false;
    }
}