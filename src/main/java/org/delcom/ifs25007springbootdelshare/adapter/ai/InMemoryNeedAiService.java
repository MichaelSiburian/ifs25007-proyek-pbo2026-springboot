package org.delcom.ifs25007springbootdelshare.adapter.ai;

import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Penyusun kebutuhan berbasis aturan (tanpa jaringan): peta mata kuliah ke barang + kata kunci pada cerita.
 * Dipakai di pengujian dan sebagai cadangan bila layanan AI tidak tersedia.
 */
public class InMemoryNeedAiService implements INeedAiService {

    static final Map<String, List<String>> NEED = Map.of(
            "AOK", List.of("mouse", "kalkulator"),
            "JARKOM", List.of("penggaris"),
            "Kalkulus", List.of("kalkulator", "buku kalkulus"),
            "Fisika Dasar", List.of("kalkulator", "penggaris"),
            "Basis Data", List.of("mouse"),
            "Pemrograman", List.of("mouse"),
            "Statistika", List.of("kalkulator"),
            "Algoritma", List.of("kertas"),
            "Sistem Digital", List.of("kabel hdmi", "kalkulator"));

    static final List<String> KEYWORDS = List.of("mouse", "kalkulator", "alat tulis", "kertas", "penggaris", "kabel",
            "jas", "payung", "power bank", "kamera", "remote", "kemeja");

    @Override
    public List<NeedSuggestion> suggest(NeedQuery query) {
        List<NeedSuggestion> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String course : query.courses()) {
            for (String kw : NEED.getOrDefault(course, List.of())) {
                if (seen.add(kw)) {
                    out.add(new NeedSuggestion(kw, "Rekomendasi untuk mata kuliah " + course));
                }
            }
        }
        String story = query.story() == null ? "" : query.story().toLowerCase(Locale.ROOT);
        for (String kw : KEYWORDS) {
            String name = "kabel".equals(kw) ? "kabel hdmi" : kw;
            if (story.contains(kw) && seen.add(name)) {
                out.add(new NeedSuggestion(name, "Disebut dalam ceritamu"));
            }
        }
        return out;
    }
}
