package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.AiSearchRecord;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.Rating;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService.NeedQuery;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService.NeedSuggestion;
import org.delcom.ifs25007springbootdelshare.domain.repository.IAiSearchRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IRatingRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** AI Search: AI menyusun daftar kebutuhan, aplikasi mencocokkannya dengan stok barang di DelShare. */
public class AiSearchUseCase {

    private static final int FIT_PRODI = 2;
    private static final int FIT_GENERAL = 1;
    private static final int FIT_OTHER_PRODI = -1;
    private static final int NOT_FOUND_RANK = -9;

    /** Formulir AI Search. */
    public record AiSearchCommand(String prodi, String angkatan, List<String> courses, String story,
            String neededWhen) {}

    /** Satu hasil rekomendasi; item null berarti disarankan tetapi belum tersedia. */
    public record Recommendation(String suggestedName, String reason, Item item, int fit) {

        public boolean available() {
            return item != null;
        }
    }

    private final INeedAiService ai;
    private final IItemRepository items;
    private final IRatingRepository ratings;
    private final IAiSearchRepository history;
    private final Clock clock;

    public AiSearchUseCase(INeedAiService ai, IItemRepository items, IRatingRepository ratings,
            IAiSearchRepository history, Clock clock) {
        this.ai = ai;
        this.items = items;
        this.ratings = ratings;
        this.history = history;
        this.clock = clock;
    }

    /** userId dipakai untuk pembatasan laju dan audit AI; boleh null untuk pemanggil sistem. */
    public List<Recommendation> search(Integer userId, AiSearchCommand c) {
        required(Validation.filled(c.prodi(), c.angkatan(), c.courses(), c.neededWhen())
                && !c.courses().isEmpty(), "Program studi, angkatan, mata kuliah, dan waktu kebutuhan wajib diisi.");
        List<NeedSuggestion> suggestions = ai.suggest(new NeedQuery(c.prodi(), c.angkatan(), c.courses(),
                c.story() == null ? "" : c.story(), c.neededWhen(), userId));
        Set<String> seen = new HashSet<>();
        return suggestions.stream()
                .filter(s -> seen.add(s.name().toLowerCase(Locale.ROOT)))
                .map(s -> match(s, c.prodi()))
                .sorted(Comparator.comparingInt((Recommendation r) -> r.available() ? r.fit() : NOT_FOUND_RANK)
                        .reversed())
                .toList();
    }

    /** Menyimpan hasil pencarian ke riwayat pengguna. */
    public AiSearchRecord save(Integer userId, AiSearchCommand c, List<Recommendation> result) {
        String names = result.stream().map(Recommendation::suggestedName).collect(Collectors.joining(", "));
        return history.save(new AiSearchRecord(null, userId, c.prodi(), c.angkatan(), String.join(", ", c.courses()),
                c.story() == null ? "" : c.story(), c.neededWhen(), names, LocalDateTime.now(clock)));
    }

    public List<AiSearchRecord> history(Integer userId) {
        return history.findByUserId(userId);
    }

    private Recommendation match(NeedSuggestion s, String prodi) {
        String kw = s.name().trim().toLowerCase(Locale.ROOT);
        Item found = items.findAll().stream()
                .filter(i -> !i.deleted())
                .filter(i -> {
                    String n = i.name().toLowerCase(Locale.ROOT);
                    return n.contains(kw) || kw.contains(n);
                })
                .sorted(Comparator.comparingInt((Item i) -> fit(i, prodi))
                        .thenComparingDouble(this::average).reversed())
                .findFirst().orElse(null);
        String name = kw.substring(0, 1).toUpperCase(Locale.ROOT) + kw.substring(1);
        if (found == null) {
            return new Recommendation(name, s.reason(), null, 0);
        }
        int fit = fit(found, prodi);
        String reason = fit == FIT_OTHER_PRODI ? s.reason() + " · ditujukan untuk prodi lain"
                : fit == FIT_PRODI ? s.reason() + " · cocok untuk prodimu" : s.reason();
        return new Recommendation(found.name(), reason, found, fit);
    }

    private static int fit(Item i, String prodi) {
        if (i.recommendedProdi().isEmpty()) {
            return FIT_GENERAL;
        }
        return i.recommendedProdi().contains(prodi) ? FIT_PRODI : FIT_OTHER_PRODI;
    }

    private double average(Item i) {
        return ratings.findByItemId(i.id()).stream().mapToInt(Rating::stars).average().orElse(0);
    }
}
