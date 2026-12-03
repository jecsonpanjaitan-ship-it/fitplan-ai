package com.fitplan.service;

import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.MealType;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.fitplan.domain.FoodPreference.BUDGET;
import static com.fitplan.domain.FoodPreference.HALAL;
import static com.fitplan.domain.FoodPreference.HIGH_PROTEIN;
import static com.fitplan.domain.FoodPreference.VEGETARIAN;
import static com.fitplan.domain.MealType.BREAKFAST;
import static com.fitplan.domain.MealType.DINNER;
import static com.fitplan.domain.MealType.LUNCH;
import static com.fitplan.domain.MealType.SNACK;

/**
 * Pustaka resep bawaan (di kode, bukan di database). Semua resep tanpa babi dan alkohol, jadi halal.
 * Nilai gizi adalah perkiraan.
 */
@Component
public class MealLibrary {

    private final Map<String, Recipe> byId = new LinkedHashMap<>();

    public MealLibrary() {
        // ----- Sarapan -----
        add("oatmeal-pisang", "Oatmeal pisang & kacang", BREAKFAST, 320, 14, 48, 9, 10, tags(VEGETARIAN, BUDGET),
                List.of("Oat instan 50 g", "Susu atau air 200 ml", "Pisang 1 buah", "Kacang tanah sangrai 1 sdm"),
                List.of("Masak oat dengan susu atau air selama 3 menit sambil diaduk.",
                        "Iris pisang, taruh di atas oat.", "Taburi kacang tanah dan sajikan hangat."));
        add("telur-orak-arik", "Telur orak-arik & roti gandum", BREAKFAST, 340, 20, 28, 16, 10, tags(HIGH_PROTEIN, BUDGET),
                List.of("Telur 2 butir", "Roti gandum 2 lembar", "Tomat 1 buah", "Garam dan lada secukupnya"),
                List.of("Kocok telur dengan sedikit garam dan lada.",
                        "Orak-arik di teflon antilengket hingga matang lembut.",
                        "Sajikan dengan roti gandum dan irisan tomat."));
        add("bubur-kacang-hijau", "Bubur kacang hijau", BREAKFAST, 290, 12, 52, 4, 25, tags(VEGETARIAN, BUDGET),
                List.of("Kacang hijau 60 g", "Santan encer 100 ml", "Jahe 1 ruas", "Gula merah 1 sdt"),
                List.of("Rebus kacang hijau dengan jahe hingga empuk, sekitar 20 menit.",
                        "Tambahkan santan dan gula merah, masak 5 menit lagi.", "Sajikan hangat."));
        add("smoothie-pisang", "Smoothie pisang & yogurt", BREAKFAST, 280, 15, 42, 5, 5, tags(VEGETARIAN, HIGH_PROTEIN),
                List.of("Pisang 1 buah", "Yogurt plain 150 g", "Susu 100 ml", "Madu 1 sdt"),
                List.of("Masukkan semua bahan ke blender.", "Blender hingga halus dan sajikan dingin."));
        add("telur-rebus-buah", "Telur rebus & buah", BREAKFAST, 250, 15, 22, 11, 12, tags(HIGH_PROTEIN, BUDGET),
                List.of("Telur 2 butir", "Pepaya atau jeruk 1 porsi", "Garam secukupnya"),
                List.of("Rebus telur 9 menit lalu dinginkan dan kupas.", "Sajikan dengan buah potong."));
        add("tempe-orek-sarapan", "Nasi tempe orek & timun", BREAKFAST, 380, 17, 52, 11, 15, tags(VEGETARIAN, BUDGET),
                List.of("Nasi putih 100 g", "Tempe 80 g", "Kecap manis 1 sdm", "Bawang putih 2 siung", "Timun 1/2 buah"),
                List.of("Potong dadu tempe dan goreng dengan sedikit minyak.",
                        "Tumis bawang putih, masukkan tempe dan kecap manis.", "Sajikan dengan nasi dan timun."));

        // ----- Makan siang -----
        add("nasi-ayam-panggang", "Nasi merah, ayam panggang & sayur", LUNCH, 520, 38, 55, 14, 25, tags(HIGH_PROTEIN),
                List.of("Dada ayam fillet 150 g", "Nasi merah matang 150 g", "Brokoli dan wortel 100 g", "Bawang putih 2 siung", "Kecap manis 1 sdm"),
                List.of("Lumuri ayam dengan bawang putih dan kecap manis, diamkan 10 menit.",
                        "Panggang ayam di teflon hingga matang, sekitar 12 menit.",
                        "Kukus brokoli dan wortel selama 5 menit.", "Sajikan bersama nasi merah hangat."));
        add("gado-gado", "Gado-gado bumbu kacang", LUNCH, 460, 18, 45, 24, 20, tags(VEGETARIAN, BUDGET),
                List.of("Kentang rebus 100 g", "Kangkung dan kol 150 g", "Tahu 1 potong", "Telur rebus 1 butir", "Bumbu kacang 3 sdm"),
                List.of("Rebus sayuran sebentar agar tetap renyah.", "Goreng tahu hingga kecokelatan.",
                        "Tata semua bahan di piring lalu siram bumbu kacang."));
        add("soto-ayam", "Soto ayam bening & nasi", LUNCH, 440, 30, 48, 12, 30, tags(HIGH_PROTEIN),
                List.of("Dada ayam 120 g", "Nasi putih 120 g", "Soun 20 g", "Kunyit, jahe, serai", "Seledri dan bawang goreng"),
                List.of("Rebus ayam dengan kunyit, jahe, dan serai hingga empuk.", "Suwir ayam, saring kaldunya.",
                        "Sajikan nasi dengan ayam, soun, dan kuah panas, taburi seledri."));
        add("pecel-sayur", "Pecel sayur & tempe", LUNCH, 430, 20, 46, 17, 20, tags(VEGETARIAN, BUDGET),
                List.of("Bayam, kacang panjang, tauge 150 g", "Tempe 80 g", "Nasi putih 100 g", "Sambal pecel 2 sdm"),
                List.of("Rebus semua sayuran sebentar lalu tiriskan.", "Goreng tempe dengan sedikit minyak.",
                        "Siram sambal pecel di atas sayur, sajikan dengan nasi."));
        add("nasi-tuna", "Nasi tuna & tumis sayur", LUNCH, 480, 34, 52, 13, 15, tags(HIGH_PROTEIN, BUDGET),
                List.of("Tuna kaleng dalam air 1 kaleng", "Nasi putih 150 g", "Buncis dan wortel 100 g", "Bawang putih 2 siung"),
                List.of("Tumis bawang putih, masukkan sayur hingga empuk-renyah.", "Tiriskan tuna lalu campur ke tumisan.",
                        "Sajikan di atas nasi hangat."));
        add("tahu-isi-sayur", "Tahu isi & sup sayur", LUNCH, 410, 22, 40, 16, 25, tags(VEGETARIAN),
                List.of("Tahu putih 3 potong", "Tauge dan wortel parut 60 g", "Sup sayur 1 mangkuk", "Nasi putih 100 g"),
                List.of("Belah tahu dan isi dengan tauge dan wortel.", "Panggang tahu di teflon hingga kecokelatan.",
                        "Sajikan dengan sup sayur dan nasi."));

        // ----- Makan malam -----
        add("pepes-tahu", "Pepes tahu & tumis kangkung", DINNER, 430, 24, 32, 22, 30, tags(VEGETARIAN, BUDGET),
                List.of("Tahu putih 3 potong", "Kangkung 100 g", "Daun kemangi", "Bawang merah, bawang putih, cabai", "Daun pisang"),
                List.of("Hancurkan tahu, campur dengan bumbu halus dan kemangi.", "Bungkus dengan daun pisang, kukus 20 menit.",
                        "Tumis kangkung dengan bawang putih dan sajikan bersama pepes."));
        add("ikan-bakar", "Ikan bakar & lalapan", DINNER, 410, 36, 22, 18, 25, tags(HIGH_PROTEIN),
                List.of("Ikan kembung atau nila 150 g", "Jeruk nipis 1 buah", "Nasi merah 100 g", "Timun dan kemangi"),
                List.of("Lumuri ikan dengan jeruk nipis dan garam.", "Bakar atau panggang hingga matang di kedua sisi.",
                        "Sajikan dengan nasi merah dan lalapan."));
        add("tempe-orek-malam", "Tempe orek, nasi merah & capcay", DINNER, 450, 22, 56, 14, 25, tags(VEGETARIAN, BUDGET),
                List.of("Tempe 100 g", "Nasi merah 120 g", "Sayur capcay 150 g", "Kecap manis 1 sdm"),
                List.of("Potong tempe dan tumis dengan kecap manis hingga kering.", "Tumis sayuran capcay hingga matang.",
                        "Sajikan bersama nasi merah."));
        add("ayam-kukus-jahe", "Ayam kukus jahe & bok choy", DINNER, 400, 36, 24, 14, 25, tags(HIGH_PROTEIN),
                List.of("Dada ayam 150 g", "Jahe 1 ruas", "Bok choy 100 g", "Kecap asin sedikit"),
                List.of("Lumuri ayam dengan jahe parut dan kecap asin.", "Kukus ayam 20 menit.",
                        "Rebus bok choy sebentar dan sajikan bersama."));
        add("sup-tahu-telur", "Sup tahu telur & sayur", DINNER, 350, 24, 20, 17, 20, tags(VEGETARIAN, HIGH_PROTEIN, BUDGET),
                List.of("Tahu 2 potong", "Telur 1 butir", "Wortel dan sawi 100 g", "Bawang putih 2 siung"),
                List.of("Tumis bawang putih, tambahkan air hingga mendidih.", "Masukkan tahu dan sayuran, masak 8 menit.",
                        "Pecahkan telur ke dalam kuah, aduk pelan, sajikan."));
        add("capcay-ayam", "Capcay ayam & nasi", DINNER, 440, 28, 48, 14, 25, tags(HIGH_PROTEIN),
                List.of("Dada ayam 100 g", "Sayur capcay 200 g", "Nasi putih 120 g", "Bawang putih 2 siung"),
                List.of("Tumis bawang putih lalu ayam hingga berubah warna.", "Masukkan sayur dan sedikit air, masak 5 menit.",
                        "Sajikan dengan nasi."));

        // ----- Camilan -----
        add("yogurt-buah", "Yogurt dan buah potong", SNACK, 150, 8, 22, 3, 5, tags(VEGETARIAN),
                List.of("Yogurt plain 120 g", "Buah potong 1 porsi", "Madu 1 sdt"),
                List.of("Tuang yogurt ke mangkuk.", "Tata buah di atasnya dan beri madu."));
        add("kacang-rebus", "Kacang rebus", SNACK, 180, 9, 14, 10, 20, tags(VEGETARIAN, BUDGET),
                List.of("Kacang tanah dengan kulit 100 g", "Garam secukupnya"),
                List.of("Rebus kacang dengan garam hingga empuk, sekitar 20 menit.", "Tiriskan dan sajikan."));
        add("telur-rebus-snack", "Telur rebus & timun", SNACK, 140, 12, 4, 9, 10, tags(HIGH_PROTEIN, BUDGET),
                List.of("Telur 2 butir", "Timun 1/2 buah"),
                List.of("Rebus telur 9 menit, dinginkan dan kupas.", "Sajikan dengan irisan timun."));
        add("pisang-selai", "Pisang & selai kacang", SNACK, 200, 6, 30, 8, 3, tags(VEGETARIAN, BUDGET),
                List.of("Pisang 1 buah", "Selai kacang tanpa gula 1 sdm"),
                List.of("Potong pisang.", "Oleskan atau celupkan ke selai kacang."));
    }

    private static Set<FoodPreference> tags(FoodPreference... extra) {
        Set<FoodPreference> set = EnumSet.of(HALAL);
        set.addAll(List.of(extra));
        return set;
    }

    private void add(String id, String name, MealType type, int kcal, int protein, int carbs, int fat, int minutes,
                     Set<FoodPreference> tags, List<String> ingredients, List<String> steps) {
        byId.put(id, new Recipe(id, name, type, kcal, protein, carbs, fat, minutes, tags, ingredients, steps));
    }

    public Optional<Recipe> find(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    public List<Recipe> all(MealType type) {
        return byId.values().stream().filter(r -> r.type() == type).toList();
    }
}
