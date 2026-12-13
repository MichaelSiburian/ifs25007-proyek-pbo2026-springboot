package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.ChatMessage;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ItemStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.MessageKind;
import org.delcom.ifs25007springbootdelshare.domain.entity.Role;
import org.delcom.ifs25007springbootdelshare.domain.entity.ShareMethod;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.port.IPasswordHasher;
import org.delcom.ifs25007springbootdelshare.domain.repository.IChatRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.ILoanRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Data awal: akun admin (dari ROOT_*) dan, bila diminta, data contoh DelShare. */
public class SeedUseCase {

    public static final String IMG = "/icons/items/";
    public static final String AVATAR = "/icons/avatars/";

    private final IUserRepository users;
    private final IItemRepository items;
    private final ILoanRepository loans;
    private final IChatRepository chats;
    private final IPasswordHasher hasher;
    private final Notifier notifier;
    private final Clock clock;

    public SeedUseCase(IUserRepository users, IItemRepository items, ILoanRepository loans, IChatRepository chats,
            IPasswordHasher hasher, Notifier notifier, Clock clock) {
        this.users = users;
        this.items = items;
        this.loans = loans;
        this.chats = chats;
        this.hasher = hasher;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** Membuat admin bila belum ada. Mengembalikan true jika admin baru dibuat. */
    public boolean seedAdmin(String username, String password, String name, String email) {
        if (users.existsByUsername(username)) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        users.save(new User(null, username, name, name, "-", "Kemahasiswaan IT Del", "-", "", email,
                hasher.hash(password), Role.ADMIN, null, false, now, now));
        return true;
    }

    /** Data contoh untuk demo; hanya dibuat jika belum ada barang sama sekali. */
    public boolean seedDemo(String demoPassword) {
        if (!items.findAll().isEmpty()) {
            return false;
        }
        User michael = student("michael", "Michael Siburian", "Michael Handreak Siburian", "11S25007",
                "S1 Informatika", "2025", "michael", demoPassword);
        User alfredo = student("alfredo", "Alfredo Sianturi", "Alfredo Sianturi", "12S24011",
                "S1 Sistem Informasi", "2024", "alfredo", demoPassword);
        User luffy = student("luffy", "Luffy", "Monkey D. Luffy", "11S25021", "S1 Informatika", "2025", "luffy",
                demoPassword);
        User zoro = student("zoro", "Zoro", "Roronoa Zoro", "13S24030", "S1 Teknik Elektro", "2024", "zoro",
                demoPassword);
        User robin = student("robin", "Robin", "Nico Robin", "11S24015", "S1 Informatika", "2024", null,
                demoPassword);
        Item calc = item(michael, "Kalkulator", Category.ELEKTRONIK, ItemStatus.TERSEDIA, ShareMethod.DIPINJAMKAN,
                4.7, "Harap dikembalikan dalam keadaan bersih & baterai berfungsi.", "calc.jpg", null);
        Item book = item(alfredo, "Buku Kalkulus", Category.AKADEMIK, ItemStatus.MENUNGGU, ShareMethod.DIBERIKAN, 4.6,
                "Buku lengkap, ada sedikit coretan pada bab 3.", "book.jpg", null);
        item(michael, "Kertas Double Folio", Category.AKADEMIK, ItemStatus.TERSEDIA, ShareMethod.DIBERIKAN, 5,
                "Isi 10 lembar, bersih dan belum terpakai.", "folio.jpg", null);
        Item camera = item(michael, "Kamera", Category.ELEKTRONIK, ItemStatus.DIPINJAMKAN, ShareMethod.DIPINJAMKAN,
                4.8, "Harap dikembalikan dalam keadaan bersih & batre terisi.", "cam.jpg", null);
        Item remote = item(michael, "Remote Presentasi", Category.ELEKTRONIK, ItemStatus.DIPINJAMKAN,
                ShareMethod.DIPINJAMKAN, 4.7, "Baterai baru diganti, receiver USB lengkap.", "remote.jpg", null);
        item(michael, "Mouse", Category.ELEKTRONIK, ItemStatus.TERSEDIA, ShareMethod.DIPINJAMKAN, 4.8,
                "Mouse gaming berkabel, lampu RGB berfungsi baik.", "mouse.jpg", null);
        item(zoro, "Kabel HDMI", Category.ELEKTRONIK, ItemStatus.DIPINJAMKAN, ShareMethod.DIPINJAMKAN, 4.5,
                "Panjang 1,5 meter, tidak ada kerusakan.", null, "🔌");
        item(luffy, "Power Bank", Category.ELEKTRONIK, ItemStatus.TERSEDIA, ShareMethod.DIPINJAMKAN, 4.6,
                "Kapasitas 10.000 mAh, sertakan kabel pengisi.", null, "🔋");
        item(robin, "Jas Almamater", Category.PAKAIAN, ItemStatus.TERSEDIA, ShareMethod.DIPINJAMKAN, 4.9,
                "Ukuran L, sudah dicuci dan disetrika.", null, "🧥");
        item(alfredo, "Kemeja Putih", Category.PAKAIAN, ItemStatus.TERSEDIA, ShareMethod.DIBERIKAN, 4.4,
                "Ukuran M, masih layak pakai.", null, "👔");
        item(zoro, "Payung", Category.LAINNYA, ItemStatus.TERSEDIA, ShareMethod.DIPINJAMKAN, 4.5,
                "Payung lipat otomatis.", null, "☂️");
        item(luffy, "Alat Tulis Set", Category.AKADEMIK, ItemStatus.TERSEDIA, ShareMethod.DIBERIKAN, 5,
                "Pulpen, pensil, penghapus, dan penggaris kecil.", null, "✏️");
        LocalDate today = LocalDate.now(clock);
        loan(camera, zoro, michael, today, LoanStatus.MENUNGGU_PERSETUJUAN, today, today.plusDays(2));
        loan(book, michael, alfredo, today.minusDays(1), LoanStatus.SEDANG_DIPINJAM, null, today.plusDays(5));
        loan(remote, alfredo, michael, today.minusDays(2), LoanStatus.SEDANG_DIPINJAM, null, today.plusDays(3));
        loan(calc, luffy, michael, today, LoanStatus.MENUNGGU_PERSETUJUAN, today, today.plusDays(2));
        notifier.notify(michael.id(), "Permintaan peminjaman baru", "Luffy ingin meminjam Kalkulator milikmu.", "📦");
        chat(michael, alfredo, "Makasih ya kak bukunya");
        chat(alfredo, michael, "Sama sama");
        chat(luffy, michael, "Halo Kak, untuk double folio masih tersedia ya?");
        return true;
    }

    private User student(String username, String name, String full, String nim, String prodi, String angkatan,
            String avatar, String password) {
        LocalDateTime now = LocalDateTime.now(clock);
        return users.save(new User(null, username, name, full, nim, prodi, angkatan, "0812000000" + nim.substring(5),
                username + "@del.ac.id", hasher.hash(password), Role.USER, avatar == null ? null : AVATAR + avatar
                + ".jpg", false, now, now));
    }

    private Item item(User owner, String name, Category cat, ItemStatus status, ShareMethod method, double cond,
            String note, String image, String emoji) {
        LocalDateTime now = LocalDateTime.now(clock);
        return items.save(new Item(null, owner.id(), name, cat, status, method, cond, 7, note,
                emoji == null ? cat.emoji() : emoji, image == null ? null : IMG + image, List.of(), false, null, null,
                null, now, now));
    }

    private void loan(Item item, User borrower, User owner, LocalDate requested, LoanStatus status, LocalDate start,
            LocalDate end) {
        loans.save(new Loan(null, item.id(), borrower.id(), owner.id(), requested, status, start, end, null, null,
                null, false, null, false, false, false, LocalDateTime.now(clock)));
    }

    private void chat(User from, User to, String text) {
        chats.save(new ChatMessage(null, from.id(), to.id(), MessageKind.TEXT, text, null, null,
                LocalDateTime.now(clock), true));
    }
}
