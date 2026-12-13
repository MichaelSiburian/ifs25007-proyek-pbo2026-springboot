package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.clean;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ItemStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.Rating;
import org.delcom.ifs25007springbootdelshare.domain.entity.Reaction;
import org.delcom.ifs25007springbootdelshare.domain.entity.ReactionKind;
import org.delcom.ifs25007springbootdelshare.domain.entity.ShareMethod;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.AccessDeniedException;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IRatingRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IReactionRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Katalog barang: tambah, ubah, cari, detail, suka/favorit, dan status ketersediaan. */
public class ItemUseCase {

    public static final int DEFAULT_MAX_DAYS = 7;
    public static final int LIMIT_MAX_DAYS = 30;
    private static final Duration NEW_WINDOW = Duration.ofHours(24);

    /** Urutan hasil pencarian. */
    public enum SortBy { TERBARU, RATING, NAMA }

    /** Formulir tambah/ubah barang. */
    public record ItemCommand(String name, Category category, ShareMethod method, double condition, Integer maxDays,
            String description, List<String> recommendedProdi, boolean agreed, Upload image) {}

    /** Filter pencarian barang. */
    public record ItemFilter(String keyword, Category category, ItemStatus status, ShareMethod method,
            Integer ownerId, SortBy sort) {

        public static ItemFilter all() {
            return new ItemFilter(null, null, null, null, null, SortBy.TERBARU);
        }
    }

    /** Barang beserta data turunannya untuk kartu daftar. */
    public record ItemCard(Item item, User owner, double ratingAverage, int ratingCount, int likes, boolean fresh) {

        public String ratingText() {
            return ratingCount == 0 ? "Belum ada rating" : String.format(Locale.ROOT, "%.1f/5 (%d)", ratingAverage,
                    ratingCount);
        }
    }

    /** Detail barang dari sudut pandang pengguna yang melihatnya. */
    public record ItemDetail(ItemCard card, boolean liked, boolean favorite, String code) {}

    private final IItemRepository items;
    private final IUserRepository users;
    private final IRatingRepository ratings;
    private final IReactionRepository reactions;
    private final IFileStorage storage;
    private final Notifier notifier;
    private final Clock clock;

    public ItemUseCase(IItemRepository items, IUserRepository users, IRatingRepository ratings,
            IReactionRepository reactions, IFileStorage storage, Notifier notifier, Clock clock) {
        this.items = items;
        this.users = users;
        this.ratings = ratings;
        this.reactions = reactions;
        this.storage = storage;
        this.notifier = notifier;
        this.clock = clock;
    }

    public Item create(Integer ownerId, ItemCommand c) {
        validate(c);
        LocalDateTime now = LocalDateTime.now(clock);
        String image = c.image() == null ? null : ImageUploads.saveImage(storage, c.image());
        Item saved = items.save(new Item(null, ownerId, clean(c.name()), c.category(), ItemStatus.TERSEDIA,
                c.method(), c.condition(), maxDays(c), clean(c.description()), c.category().emoji(), image,
                prodiOf(c), false, null, null, null, now, now));
        notifier.notify(ownerId, "Barang dipublikasikan", saved.name() + " kini tersedia untuk mahasiswa lain.", "📦");
        return saved;
    }

    public Item update(Integer userId, Integer itemId, ItemCommand c) {
        Item item = find(itemId);
        requireOwner(item, userId);
        required(!item.deleted(), "Barang ini sudah dihapus.");
        validate(c);
        String image = item.imagePath();
        if (c.image() != null) {
            image = ImageUploads.saveImage(storage, c.image());
            if (item.imagePath() != null) {
                storage.delete(item.imagePath());
            }
        }
        return items.save(item.withDetails(clean(c.name()), c.category(), c.method(), c.condition(), maxDays(c),
                clean(c.description()), image, prodiOf(c), LocalDateTime.now(clock)));
    }

    public ItemDetail detail(Integer viewerId, Integer itemId) {
        Item item = items.findById(itemId).orElseThrow(() -> new EntityNotFoundException("Barang tidak tersedia."));
        User viewer = users.findById(viewerId).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
        if (item.deleted() && !viewer.isAdmin()) {
            throw new EntityNotFoundException("Barang tidak tersedia.");
        }
        return new ItemDetail(card(item), reacted(viewerId, itemId, ReactionKind.LIKE),
                reacted(viewerId, itemId, ReactionKind.FAVORITE), LoanCodes.itemCode(item));
    }

    /** Pencarian + penyaringan + pengurutan (barang yang dihapus tidak ikut). */
    public List<ItemCard> search(ItemFilter f) {
        String q = f.keyword() == null ? "" : f.keyword().trim().toLowerCase(Locale.ROOT);
        List<ItemCard> cards = items.findAll().stream()
                .filter(i -> !i.deleted())
                .filter(i -> f.category() == null || i.category() == f.category())
                .filter(i -> f.status() == null || i.status() == f.status())
                .filter(i -> f.method() == null || i.method() == f.method())
                .filter(i -> f.ownerId() == null || i.ownerId().equals(f.ownerId()))
                .filter(i -> q.isEmpty() || (i.name() + " " + i.category().label() + " " + i.description())
                        .toLowerCase(Locale.ROOT).contains(q))
                .map(this::card)
                .toList();
        return cards.stream().sorted(comparator(f.sort())).toList();
    }

    /** Saran untuk beranda: barang yang masih bisa dibagikan, terbaru di atas. */
    public List<ItemCard> suggestions(int limit) {
        return items.findAll().stream()
                .filter(i -> !i.deleted() && i.status() != ItemStatus.DIBERIKAN)
                .sorted(Comparator.comparing(Item::createdAt).thenComparing(Item::id).reversed())
                .limit(limit)
                .map(this::card)
                .toList();
    }

    public Item toggleAvailability(Integer userId, Integer itemId) {
        Item item = find(itemId);
        requireOwner(item, userId);
        required(item.status() != ItemStatus.DIBERIKAN, "Barang sudah diberikan, status tidak dapat diubah.");
        ItemStatus next = item.status() == ItemStatus.TERSEDIA ? ItemStatus.DIPINJAMKAN : ItemStatus.TERSEDIA;
        return items.save(item.withStatus(next, LocalDateTime.now(clock)));
    }

    /** Menyukai/membatalkan suka; mengembalikan status suka terbaru. */
    public boolean toggleLike(Integer userId, Integer itemId) {
        Item item = find(itemId);
        required(!item.ownerId().equals(userId), "Kamu tidak bisa menyukai barang milikmu sendiri.");
        return toggle(userId, itemId, ReactionKind.LIKE);
    }

    public boolean toggleFavorite(Integer userId, Integer itemId) {
        find(itemId);
        return toggle(userId, itemId, ReactionKind.FAVORITE);
    }

    public ItemCard card(Item item) {
        List<Rating> rs = ratings.findByItemId(item.id());
        double avg = rs.stream().mapToInt(Rating::stars).average().orElse(0);
        User owner = users.findById(item.ownerId()).orElseThrow(() -> new EntityNotFoundException("Pemilik tidak ditemukan."));
        boolean fresh = item.createdAt() != null
                && Duration.between(item.createdAt(), LocalDateTime.now(clock)).compareTo(NEW_WINDOW) < 0;
        return new ItemCard(item, owner, avg, rs.size(), reactions.findByItemAndKind(item.id(), ReactionKind.LIKE).size(),
                fresh);
    }

    private boolean toggle(Integer userId, Integer itemId, ReactionKind kind) {
        var existing = reactions.findByUserItemKind(userId, itemId, kind);
        if (existing.isPresent()) {
            reactions.deleteById(existing.get().id());
            return false;
        }
        reactions.save(new Reaction(null, userId, itemId, kind));
        return true;
    }

    private boolean reacted(Integer userId, Integer itemId, ReactionKind kind) {
        return reactions.findByUserItemKind(userId, itemId, kind).isPresent();
    }

    private Comparator<ItemCard> comparator(SortBy sort) {
        return switch (sort == null ? SortBy.TERBARU : sort) {
            case RATING -> Comparator.comparingDouble(ItemCard::ratingAverage)
                    .thenComparingInt(ItemCard::ratingCount).reversed();
            case NAMA -> Comparator.comparing(c -> c.item().name(), String.CASE_INSENSITIVE_ORDER);
            case TERBARU -> Comparator.comparing((ItemCard c) -> c.item().id()).reversed();
        };
    }

    private Item find(Integer itemId) {
        return items.findById(itemId).orElseThrow(() -> new EntityNotFoundException("Barang tidak tersedia."));
    }

    private static void requireOwner(Item item, Integer userId) {
        if (!item.ownerId().equals(userId)) {
            throw new AccessDeniedException("Hanya pemilik yang dapat mengubah barang ini.");
        }
    }

    private static void validate(ItemCommand c) {
        required(Validation.filled(c.name(), c.category(), c.description()),
                "Nama produk, kategori, dan deskripsi wajib diisi.");
        required(c.method() != null, "Pilih metode berbagi.");
        required(c.agreed(), "Kamu harus menyetujui ketentuan panduan.");
        required(c.condition() >= 1 && c.condition() <= 5, "Kondisi fisik harus antara 1 dan 5.");
    }

    private static int maxDays(ItemCommand c) {
        if (c.method() == ShareMethod.DIBERIKAN) {
            return DEFAULT_MAX_DAYS;
        }
        int d = c.maxDays() == null ? DEFAULT_MAX_DAYS : c.maxDays();
        return Math.min(LIMIT_MAX_DAYS, Math.max(1, d));
    }

    private static List<String> prodiOf(ItemCommand c) {
        return c.recommendedProdi() == null ? List.of() : List.copyOf(c.recommendedProdi());
    }
}
